import { formatTime, statusLabel } from '../library.js'
export default function GameCard({ game, onDetails, onFavorite, busy }) {
  return <article className="game-card">
    <div className={`cover cover-${game.id % 4}`} aria-hidden="true">{game.title.slice(0, 2).toUpperCase()}</div>
    <div className="game-info">
      <div className="card-heading"><button disabled={busy} className="title-button" onClick={() => onDetails(game)}>{game.title}</button>
        <button className="icon-button favorite" disabled={busy} aria-label={`${game.favorite ? 'Unfavorite' : 'Favorite'} ${game.title}`}
          aria-pressed={game.favorite} onClick={() => onFavorite(game)}>{game.favorite ? '♥' : '♡'}</button></div>
      <p className="muted">{game.platform} · {game.genre}</p>
      <p className="rating">{game.rating ? `★ ${game.rating}/5` : 'Not rated'}</p>
      <div className="card-bottom"><span>{formatTime(game.totalMinutes)}</span><span className={`pill ${game.status.toLowerCase()}`}>{statusLabel[game.status]}</span></div>
    </div>
  </article>
}
