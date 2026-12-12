import { useEffect, useState } from 'react'
import { toForm, toRequest } from '../library.js'
import { AlertTriangle } from 'lucide-react';

export default function GameForm({ initial, onSave, onCancel, busy, isDuplicate }) {
  const [form, setForm] = useState(() => toForm(initial))
  const duplicate = isDuplicate(form.title, form.platform);
  
  function change(event) {
    const { name, value, type, checked } = event.target    

    setForm(previous => ({ ...previous, [name]: type === 'checkbox' ? checked : value,
      ...(name === 'status' && value === 'COMPLETED' ? { progress: 100 } : {}) }))

  }

  function submit(event) { event.preventDefault(); if (!busy) onSave(toRequest(form)) }
  return <section className="panel" aria-labelledby="form-title">
    <h2 id="form-title">{initial ? 'Edit game' : 'Add a game'}</h2>
    <form onSubmit={submit} className="game-form">
      <label>Title<input disabled={busy} name="title" value={form.title} onChange={change} required maxLength={120} /></label>
      <label>Platform<input disabled={busy} name="platform" value={form.platform} onChange={change} required maxLength={60} /></label>
      <label>Genre<input disabled={busy} name="genre" value={form.genre} onChange={change} required maxLength={60} /></label>
      <label>Status<select disabled={busy} name="status" value={form.status} onChange={change}>
        <option value="BACKLOG">Backlog</option>
        <option value="PLAYING">Playing</option>
        <option value="COMPLETED">Completed</option>
      </select></label>
      <label>Progress (%)<input disabled={busy} readOnly={form.status === 'COMPLETED'} type="number" name="progress" min="0" max="100" required value={form.progress} onChange={change} /></label>
      <label>Rating<select disabled={busy} name="rating" value={form.rating} onChange={change}>
        <option value="">Not rated</option>{[1,2,3,4,5].map(n => <option key={n} value={n}>{n}/5</option>)}
      </select></label>
      <label className="wide">Description<textarea disabled={busy} name="description" value={form.description ?? ''} onChange={change} maxLength={1500} /></label>
      <label className="wide">Personal review<textarea disabled={busy} name="review" value={form.review ?? ''} onChange={change} maxLength={2000} /></label>
      <label className="check wide"><input disabled={busy} type="checkbox" name="favorite" checked={form.favorite} onChange={change} /> Favorite this game</label>

      {duplicate ?  <div className="warning"><AlertTriangle size={24} /><h3>This game may already be in your library</h3>
      <span id='warningMessage'>{form.title} {form.platform} was found</span></div> : ''}

      <div className="actions wide"><button type="submit" className="primary" disabled={duplicate}>{busy ? 'Saving…' : 'Save game'}</button><button type="button" disabled={busy} onClick={onCancel}>Cancel</button></div>
    </form>
  </section>
}
