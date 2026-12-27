import { useEffect, useState } from 'react';
import { AuthProvider, useAuth } from './context/AuthContext';
import { authApi, matchApi } from './services/api';
import { useMatchSocket } from './hooks/useMatchSocket';
import Scoreboard from './components/Scoreboard';
import BallFeed from './components/BallFeed';
import PredictionsPanel from './components/PredictionsPanel';
import { AskMatchPanel, ChatPanel } from './components/ChatAndAskPanel';

function MatchCentre() {
  const { user, loginUser, logoutUser } = useAuth();
  const [match, setMatch] = useState(null);
  const [balls, setBalls] = useState([]);
  const [leaderboard, setLeaderboard] = useState([]);
  const [chat, setChat] = useState([]);
  const [tab, setTab] = useState('feed');
  const [showAuth, setShowAuth] = useState(false);
  const [isSignup, setIsSignup] = useState(false);
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [authError, setAuthError] = useState(null);

  const matchId = 'demo';

  useEffect(() => {
    matchApi.getMatch(matchId).then((res) => setMatch(res.data)).catch(() => {});
    matchApi.getLeaderboard(matchId).then((res) => setLeaderboard(res.data)).catch(() => {});
    matchApi.getChat(matchId).then((res) => setChat(res.data)).catch(() => {});
  }, []);

  const { connected } = useMatchSocket(matchId, {
    onBall: (ball) => {
      setBalls((prev) => {
        if (prev.some((b) => b.seq === ball.seq)) return prev;
        // Reset local feed if sequence restarted at 1
        return ball.seq === 1 ? [ball] : [...prev, ball];
      });
      setMatch((prev) => {
        if (!prev) return prev;
        if (ball.seq === 1) {
          return {
            ...prev,
            runs: ball.runs,
            wickets: ball.wicket ? 1 : 0,
            legalBalls: ball.legal ? 1 : 0,
            currentSeq: 1,
          };
        }
        return {
          ...prev,
          runs: prev.runs + ball.runs,
          wickets: prev.wickets + (ball.wicket ? 1 : 0),
          legalBalls: prev.legalBalls + (ball.legal ? 1 : 0),
          currentSeq: ball.seq,
        };
      });
    },
    onCommentary: ({ seq, commentary }) => {
      setBalls((prev) => prev.map((b) => (b.seq === seq ? { ...b, commentary } : b)));
    },
    onChat: (msg) => {
      setChat((prev) => [...prev, msg]);
    },
    onLeaderboard: (board) => {
      setLeaderboard(board);
    },
  });

  const handleAuthSubmit = async (e) => {
    e.preventDefault();
    setAuthError(null);
    try {
      const res = isSignup ? await authApi.signup(form) : await authApi.login(form);
      loginUser(res.data.token, res.data.user);
      setShowAuth(false);
    } catch (err) {
      setAuthError(err.response?.data?.error || 'Authentication failed');
    }
  };

  return (
    <main className="app-shell">
      <header className="topbar">
        <span className="brand">Krikbuzz Live</span>
        <div>
          {user ? (
            <span style={{ fontSize: '0.85rem' }}>
              {user.name} ({user.role}){' '}
              <button className="btn-outline" onClick={logoutUser} style={{ marginLeft: 6 }}>
                Logout
              </button>
            </span>
          ) : (
            <button className="btn" onClick={() => setShowAuth(!showAuth)}>
              Login / Sign Up
            </button>
          )}
        </div>
      </header>

      {showAuth && !user && (
        <section className="card" aria-label="Authentication">
          <h2 style={{ fontSize: '1rem', marginBottom: 8 }}>
            {isSignup ? 'Create Fan Account' : 'Log In'}
          </h2>
          <form onSubmit={handleAuthSubmit} style={{ display: 'grid', gap: 8 }}>
            {isSignup && (
              <input
                className="input"
                placeholder="Your Name"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                required
              />
            )}
            <input
              className="input"
              type="email"
              placeholder="Email"
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
              required
            />
            <input
              className="input"
              type="password"
              placeholder="Password"
              value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })}
              required
            />
            <button className="btn" type="submit">
              {isSignup ? 'Sign Up' : 'Log In'}
            </button>
          </form>
          {authError && <div className="error-msg">{authError}</div>}
          <button
            className="btn-outline"
            style={{ marginTop: 8, width: '100%', fontSize: '0.8rem' }}
            onClick={() => setIsSignup(!isSignup)}
          >
            {isSignup ? 'Already have an account? Log In' : 'Need an account? Sign Up'}
          </button>
        </section>
      )}

      <Scoreboard
        match={match}
        connected={connected}
        isAdmin={user?.role === 'admin'}
        onSimulate={() => matchApi.simulateBall(matchId)}
      />

      <nav className="tabs" aria-label="Match Sections">
        {[
          ['feed', 'Commentary'],
          ['predict', 'Predict'],
          ['chat', 'Fan Chat'],
          ['ask', 'Ask AI'],
        ].map(([key, label]) => (
          <button
            key={key}
            className={`tab-btn ${tab === key ? 'active' : ''}`}
            onClick={() => setTab(key)}
          >
            {label}
          </button>
        ))}
      </nav>

      {tab === 'feed' && <BallFeed balls={balls} />}
      {tab === 'predict' && (
        <PredictionsPanel
          match={match}
          leaderboard={leaderboard}
          user={user}
          onAuthPrompt={() => setShowAuth(true)}
        />
      )}
      {tab === 'chat' && (
        <ChatPanel
          matchId={matchId}
          messages={chat}
          user={user}
          onAuthPrompt={() => setShowAuth(true)}
        />
      )}
      {tab === 'ask' && <AskMatchPanel matchId={matchId} />}
    </main>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <MatchCentre />
    </AuthProvider>
  );
}
