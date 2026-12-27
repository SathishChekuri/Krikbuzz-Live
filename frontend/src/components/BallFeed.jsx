export default function BallFeed({ balls }) {
  if (!balls.length) {
    return <div className="card" style={{ color: 'var(--muted)' }}>Waiting for first delivery...</div>;
  }

  return (
    <section className="card" aria-label="Ball by Ball Commentary">
      <h2 style={{ fontSize: '1rem', marginBottom: 8 }}>Ball-by-Ball Feed</h2>
      {[...balls].reverse().map((b) => {
        const label = b.wicket ? 'W' : b.extraType ? `${b.runs}${b.extraType}` : `${b.runs}`;
        const badgeClass = b.wicket
          ? 'badge badge-W'
          : b.runs === 6
          ? 'badge badge-6'
          : b.runs === 4
          ? 'badge badge-4'
          : 'badge';

        return (
          <div key={b.seq} className="ball-item">
            <div className={badgeClass} aria-label={`Outcome ${label}`}>{label}</div>
            <div style={{ flex: 1 }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--muted)' }}>
                Over {b.overNumber}.{b.ballInOver} • {b.bowler} to {b.batter}
              </div>
              <div style={{ fontSize: '0.92rem', marginTop: 2 }}>{b.commentary}</div>
            </div>
          </div>
        );
      })}
    </section>
  );
}
