import { formatTime } from '../library.js'

function Stat({ label, value, icon }) {
  return <div className="stat"><span className="stat-icon" aria-hidden="true">{icon}</span><div><span className="muted">{label}</span><strong>{value}</strong></div></div>
}

export default function Dashboard({ stats, playing, onDetails, busy = false }) {
  return <><div className="stats-grid">
    <Stat label="Total games" value={stats?.totalGames ?? '—'} icon="▦" />
    <Stat label="Time played" value={stats ? formatTime(stats.totalMinutes) : '—'} icon="◷" />
    <Stat label="Favorites" value={stats?.favorites ?? '—'} icon="♡" />
  </div><h2>Continue playing</h2>
  <div className="continue-grid">{playing.length ? playing.slice(0, 4).map(g => <button disabled={busy} className="continue-card" key={g.id} onClick={() => onDetails(g)}>
    <strong>{g.title}</strong><span className="muted">{formatTime(g.totalMinutes)} played · {g.progress}%</span><progress max="100" value={g.progress} />
  </button>) : <p className="muted">Mark a game as Playing to see it here.</p>}</div></>
}
