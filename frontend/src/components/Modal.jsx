import { useState } from 'react'
import { todayLocal } from '../library.js'
import { createPortal } from 'react-dom'

export default function EditSessionModal({ session, busy, onClose, onSave }) {
  const [date, setDate] = useState(session.playedOn)
  const [minutes, setMinutes] = useState(String(session.minutes))

  function handleSubmit(event) {
    event.preventDefault()
    onSave({ playedOn: date, minutes: Number(minutes) })
  }

  return createPortal(
      <div style={{
      position: 'fixed',
      top: 0,
      left: 0,
      right: 0,
      bottom: 0,
      backgroundColor: 'rgba(0, 0, 0, 0.5)',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center'
    }}>

    <div className="modal-overlay" onClick={onClose}>
      <div className="modal-content panel" onClick={e => e.stopPropagation()}>
        <h3>Edit play session</h3>
        <form className="session-form" onSubmit={handleSubmit}>
          <label>
            Date
            <input
              disabled={busy}
              type="date"
              required
              max={todayLocal()}
              value={date}
              onChange={e => setDate(e.target.value)}
            />
          </label>
          <label>
            Minutes
            <input
              disabled={busy}
              type="number"
              required
              min="1"
              max="1440"
              value={minutes}
              onChange={e => setMinutes(e.target.value)}
            />
          </label>
          <div className="actions">
            <button type="button" disabled={busy} onClick={onClose}>Cancel</button>
            <button className="primary" type="submit" disabled={busy}>Save changes</button>
          </div>
        </form>
      </div>
    </div>
  </div>,
    document.body
  )
}
