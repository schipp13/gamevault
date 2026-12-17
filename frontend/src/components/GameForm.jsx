import { useState, } from 'react'
import { toForm, toRequest, todayLocal } from '../library.js'

export default function GameForm({ initial, onSave, onCancel, busy }) {
  const [form, setForm] = useState(() => toForm(initial))
  const [purchaseInfo, setPurchaseInfo] = useState({
    purchasedOn: initial?.purchaseInfo?.purchasedOn ?? '',
    purchasedFrom: initial?.purchaseInfo?.purchasedFrom ?? '',
    purchasePrice: initial?.purchaseInfo?.purchasePrice ?? '',
    purchaseStatus: initial?.purchaseInfo?.purchaseStatus ?? ''
  })

  let isChecked = purchaseInfo?.purchaseStatus?.toLowerCase() === 'free' ? true : false;

  const handleCheckBox = (event) => {
      isChecked = event.target.checked;
      if (isChecked) {
        setPurchaseInfo(previous => ({
           ...previous,
          purchasePrice: "0.00",
          purchaseStatus: "FREE"
        }));
      } else {
        setPurchaseInfo(previous => ({
          ...previous,
          purchasePrice: initial?.purchaseInfo?.purchasePrice,
          purchaseStatus: ""
        }));
      }
  }

  function change(event) {
    const { name, value, type, checked } = event.target
    setForm(previous => ({ ...previous, [name]: type === 'checkbox' ? checked : value,
      ...(name === 'status' && value === 'COMPLETED' ? { progress: 100 } : {}) }))

      setPurchaseInfo(previous => ({ ...previous, [name]: value }))      
  }
 
  function submit(event) { event.preventDefault(); if (!busy) onSave(toRequest({ ...form, purchaseInfo: { purchasedOn: purchaseInfo.purchasedOn, purchasedFrom: purchaseInfo.purchasedFrom, purchasePrice: purchaseInfo.purchasePrice, purchaseStatus: purchaseInfo.purchaseStatus } })) }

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
      <hr />
        <label>Purchase Date<input disabled={busy} type="date" name="purchasedOn" max={todayLocal()} value={purchaseInfo?.purchasedOn} onChange={(e) => setPurchaseInfo(previous => ({ ...previous, purchasedOn: e.target.value })) } /></label>
        <label>Purchase From<input disabled={busy} name="purchasedFrom" value={purchaseInfo?.purchasedFrom ?? 'Unknown'} onChange={(e) => setPurchaseInfo(previous => ({ ...previous, purchasedFrom: e.target.value })) } maxLength={100} /></label>
        <label>Purchase Price<input disabled={busy || isChecked} type="number" name="purchasePrice" min="0" step="0.01" value={purchaseInfo?.purchasePrice ?? '0'} onChange={(e) => setPurchaseInfo(previous => ({ ...previous, purchasePrice: parseFloat(e.target.value) })) } /></label>

        <label className="check"><input disabled={busy} type="checkbox" name="recievedFree" value={purchaseInfo?.purchaseStatus} checked={isChecked} onChange={handleCheckBox} />I acquired this game for free.</label>
      <hr />
      <label className="wide">Description<textarea disabled={busy} name="description" value={form.description ?? ''} onChange={change} maxLength={1500} /></label>
      <label className="wide">Personal review<textarea disabled={busy} name="review" value={form.review ?? ''} onChange={change} maxLength={2000} /></label>
      <label className="check wide"><input disabled={busy} type="checkbox" name="favorite" checked={form.favorite} onChange={change} /> Favorite this game</label>
      <div className="actions wide"><button type="submit" className="primary" disabled={busy}>{busy ? 'Saving…' : 'Save game'}</button><button type="button" disabled={busy} onClick={onCancel}>Cancel</button></div>
    </form>
  </section>
}
