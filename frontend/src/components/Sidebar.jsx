const views = [['dashboard', '⌂', 'Dashboard'], ['library', '▦', 'My Library'],
  ['favorites', '♡', 'Favorites'], ['sessions', '◷', 'Play Sessions'], ['reviews', '☆', 'Reviews']]
export default function Sidebar({ view, onNavigate, busy = false }) {
  return <aside className="sidebar">
    <div className="brand"><span>◈</span> GAMEVAULT</div>
    <nav aria-label="Main navigation">
      {views.map(([id, icon, label]) => <button key={id} type="button" disabled={busy}
        className={view === id ? 'nav active' : 'nav'} aria-current={view === id ? 'page' : undefined}
        onClick={() => onNavigate(id)}><span aria-hidden="true">{icon}</span>{label}</button>)}
    </nav>
    <p className="sidebar-note">Personal library · local edition</p>
  </aside>
}
