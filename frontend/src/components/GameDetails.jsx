import { useState } from 'react'
import { formatTime, statusLabel, todayLocal } from '../library.js'
import EditSessionModal from './Modal.jsx'

export default function GameDetails({ game, onEdit, onDelete, onBack, onSession, onRemoveSession, onEditSession, busy }) {
  const [date, setDate] = useState(todayLocal)
  const [minutes, setMinutes] = useState('30')
  const [editingSession, setEditingSession] = useState(null)

  function submit(event) { event.preventDefault(); 
    if (!busy) onSession({ playedOn: date, minutes: Number(minutes) }) }

  async function handleSaveEdit(updatedData) {
    if (busy) return
    await onEditSession(editingSession.id, updatedData)
    setEditingSession(null) 
  }

  return <section className="panel">
    <button onClick={onBack} disabled={busy}>← Back to library</button>
    <h2>{game.title}</h2><p className="muted">{game.platform} · {game.genre} · {statusLabel[game.status]}</p>
    <p>{game.description || 'No description yet.'}</p>
    <label>Progress: {game.progress}%<progress value={game.progress} max="100" /></label>
    <p>Total played: <strong>{formatTime(game.totalMinutes)}</strong></p>
    <div className="actions"><button className="primary" disabled={busy} onClick={onEdit}>Edit game / review</button>
      <button className="danger" disabled={busy} onClick={onDelete}>Delete game</button></div>
    <h3>Personal review</h3><p className="rating">{game.rating ? `★ ${game.rating}/5` : 'Not rated'}</p><p>{game.review || 'No review yet.'}</p>
    <h3>Log a play session</h3>
    <form className="session-form" onSubmit={submit}>
      <label>Date<input disabled={busy} type="date" required max={todayLocal()} value={date} onChange={e => setDate(e.target.value)} /></label>
      <label>Minutes<input disabled={busy} type="number" required min="1" max="1440" value={minutes} onChange={e => setMinutes(e.target.value)} /></label>
      <button className="primary" disabled={busy} type="submit">Log session</button>
    </form>
    <h3>Session history</h3>
    {game.sessions.length === 0 ? <p className="muted">Nothing logged yet.</p> : <ul className="session-list">
      {game.sessions.map(s => <li key={s.id}><span>{s.playedOn} · {formatTime(s.minutes)}</span>         
        <button disabled={busy} onClick={() => setEditingSession(s)}>Edit</button>
        <button disabled={busy} onClick={() => onRemoveSession(s.id)} aria-label={`Remove session on ${s.playedOn} (${s.minutes} minutes)`}>Remove</button></li>)
      }
    </ul>}
    
     {editingSession && (
      <EditSessionModal
        session={editingSession}
        busy={busy}
        onClose={() => setEditingSession(null)}
        onSave={handleSaveEdit}
      />
    )}
  </section>
}
