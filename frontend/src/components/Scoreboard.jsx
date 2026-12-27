export default function Scoreboard({ match, connected, isAdmin, onSimulate }) {
  if (!match) return <div className="card">Loading scoreboard...</div>;

  const overs = `${Math.floor(match.legalBalls / 6)}.${match.legalBalls % 6}`;
  const runRate = match.legalBalls > 0
    ? (match.runs / (match.legalBalls / 6)).toFixed(2)
    : '0.00';

  return (
    <section className="card" aria-label="Live Scoreboard">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <span style={{ fontSize: '0.85rem', color: 'var(--muted)' }}>{match.title}</span>
        <span style={{ fontSize: '0.8rem', fontWeight: 700 }} aria-live="polite">
          <span
            className="status-dot"
            style={{ background: connected ? 'var(--accent)' : 'var(--danger)' }}
          />
          {connected ? 'LIVE' : 'RECONNECTING...'}
        </span>
      </div>

      <div className="score-row">
        <div>
          <span style={{ fontWeight: 700, marginRight: 8 }}>{match.teamA}</span>
          <span className="score-big">{match.runs}/{match.wickets}</span>
        </div>
        <div style={{ textAlign: 'right' }}>
          <div style={{ fontWeight: 700 }}>Overs: {overs}</div>
          <div style={{ fontSize: '0.85rem', color: 'var(--muted)' }}>CRR: {runRate}</div>
        </div>
      </div>

      {isAdmin && (
        <div style={{ marginTop: 10 }}>
          <button className="btn-outline" onClick={onSimulate} style={{ fontSize: '0.8rem' }}>
            + Simulate Ball (Admin)
          </button>
        </div>
      )}
    </section>
  );
}
