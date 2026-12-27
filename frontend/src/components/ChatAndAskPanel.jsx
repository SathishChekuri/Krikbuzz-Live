import { useState } from 'react';
import { matchApi } from '../services/api';

export function ChatPanel({ matchId, messages, user, onAuthPrompt }) {
  const [text, setText] = useState('');
  const [error, setError] = useState(null);
  const [sending, setSending] = useState(false);

  const handleSend = async (e) => {
    e.preventDefault();
    if (!user) return onAuthPrompt();
    if (!text.trim()) return;

    setSending(true);
    setError(null);
    try {
      await matchApi.sendChat(matchId, text);
      setText('');
    } catch (err) {
      if (err.response?.status === 422) {
        setError('Message blocked by AI moderation for abusive language.');
      } else if (err.response?.status === 429) {
        setError('Slow down! Max 5 messages per 10 seconds.');
      } else {
        setError('Failed to send message.');
      }
    } finally {
      setSending(false);
    }
  };

  return (
    <section className="card" aria-label="Fan Chat">
      <h2 style={{ fontSize: '1rem', marginBottom: 8 }}>Live Fan Chat</h2>
      <div style={{ maxHeight: 280, overflowY: 'auto', marginBottom: 10 }}>
        {!messages.length ? (
          <p style={{ color: 'var(--muted)', fontSize: '0.85rem' }}>No messages yet. Say hi!</p>
        ) : (
          messages.map((m, i) => (
            <div key={m.id || i} style={{ padding: '6px 0', borderBottom: '1px solid var(--border)' }}>
              <strong style={{ color: 'var(--accent)', fontSize: '0.85rem' }}>{m.userName}: </strong>
              <span style={{ fontSize: '0.9rem' }}>{m.text}</span>
            </div>
          ))
        )}
      </div>

      <form onSubmit={handleSend} style={{ display: 'flex', gap: 8 }}>
        <input
          className="input"
          aria-label="Chat message"
          placeholder={user ? 'Cheer for your team...' : 'Log in to chat'}
          value={text}
          onChange={(e) => setText(e.target.value)}
        />
        <button className="btn" type="submit" disabled={sending}>
          Send
        </button>
      </form>
      {error && <div className="error-msg" role="alert">{error}</div>}
    </section>
  );
}

export function AskMatchPanel({ matchId }) {
  const [question, setQuestion] = useState('');
  const [answer, setAnswer] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleAsk = async (e) => {
    e.preventDefault();
    if (!question.trim()) return;
    setLoading(true);
    try {
      const res = await matchApi.askMatch(matchId, question);
      setAnswer(res.data.answer);
    } catch {
      setAnswer('Unable to answer right now. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <section className="card" aria-label="Ask the Match AI">
      <h2 style={{ fontSize: '1rem', marginBottom: 4 }}>Ask the Match (AI)</h2>
      <p style={{ fontSize: '0.82rem', color: 'var(--muted)', marginBottom: 10 }}>
        Answers strictly from live match data (e.g., "Who is the top scorer?", "How many sixes?").
      </p>

      <form onSubmit={handleAsk} style={{ display: 'flex', gap: 8 }}>
        <input
          className="input"
          aria-label="Ask a question about the match"
          placeholder="Who is the top scorer?"
          value={question}
          onChange={(e) => setQuestion(e.target.value)}
        />
        <button className="btn" type="submit" disabled={loading}>
          {loading ? '...' : 'Ask'}
        </button>
      </form>

      {answer && (
        <div className="success-msg" style={{ marginTop: 10 }} role="status">
          {answer}
        </div>
      )}
    </section>
  );
}
