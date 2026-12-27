import { useState } from 'react';
import { matchApi } from '../services/api';

export default function PredictionsPanel({ match, leaderboard, user, onAuthPrompt }) {
  const [status, setStatus] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(false);

  const currentOver = match ? Math.floor(match.legalBalls / 6) : 0;
  const targetOver = currentOver + 1;

  const handlePredict = async (bucket) => {
    if (!user) return onAuthPrompt();
    setLoading(true);
    setError(null);
    setStatus(null);
    try {
      await matchApi.predictOver(match.id, {
        innings: match.innings,
        over: targetOver,
        bucket,
      });
      setStatus(`Locked in "${bucket}" runs for Over ${targetOver + 1}!`);
    } catch (err) {
      setError(err.response?.data?.message || 'Prediction locked or already submitted for this over.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <section className="card" aria-label="Over Predictions">
        <h2 style={{ fontSize: '1rem' }}>Predict Over #{targetOver + 1} Runs</h2>
        <p style={{ fontSize: '0.85rem', color: 'var(--muted)', marginTop: 4 }}>
          10 pts for exact bucket • 3 pts for adjacent bucket • Locks when over starts
        </p>

        <div className="bucket-grid">
          {['0-5', '6-10', '11+'].map((bucket) => (
            <button
              key={bucket}
              className="btn"
              disabled={loading}
              onClick={() => handlePredict(bucket)}
            >
              {bucket} Runs
            </button>
          ))}
        </div>

        {status && <div className="success-msg" role="status">{status}</div>}
        {error && <div className="error-msg" role="alert">{error}</div>}
      </section>

      <section className="card" aria-label="Live Leaderboard">
        <h2 style={{ fontSize: '1rem', marginBottom: 8 }}>Live Fan Leaderboard</h2>
        {!leaderboard.length ? (
          <p style={{ fontSize: '0.85rem', color: 'var(--muted)' }}>
            No scored predictions yet. Predict an over to climb the board!
          </p>
        ) : (
          leaderboard.map((entry, idx) => (
            <div
              key={entry.userId}
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                padding: '8px 0',
                borderBottom: '1px solid var(--border)',
              }}
            >
              <span>
                <strong>#{idx + 1}</strong> {entry.name}
              </span>
              <span style={{ fontWeight: 700, color: 'var(--accent)' }}>{entry.points} pts</span>
            </div>
          ))
        )}
      </section>
    </div>
  );
}
