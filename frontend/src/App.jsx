import { useEffect, useState } from 'react'
import { gamesApi } from './api/games.js'
import { filterGames, formatTime, summarizeGames, toRequest } from './library.js'
import Sidebar from './components/Sidebar.jsx'
import Dashboard from './components/Dashboard.jsx'
import GameCard from './components/GameCard.jsx'
import GameForm from './components/GameForm.jsx'
import GameDetails from './components/GameDetails.jsx'

const headings = {
  dashboard: 'Your game library',
  library: 'My library',
  favorites: 'Favorites',
  sessions: 'Play sessions',
  reviews: 'Reviews',
}

const filters = [
  ['ALL', 'All games'], ['PLAYING', 'Playing'],
  ['COMPLETED', 'Completed'], ['BACKLOG', 'Backlog'], ['ARCHIVED', 'Archived']
]

export default function App() {
  // null means no successful load yet; [] means a genuinely empty library.
  const [games, setGames] = useState(null)
  const [view, setView] = useState('dashboard')
  const [search, setSearch] = useState('')
  const [status, setStatus] = useState('ALL')
  const [sort, setSort] = useState('title')
  const [selectedId, setSelectedId] = useState(null)
  const [editing, setEditing] = useState(null)
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [reload, setReload] = useState(0)
  const [archived, setArchived] = useState(false)

  useEffect(() => {
    const controller = new AbortController()

    if(archived){     
        gamesApi.getArchivedGames(controller.signal)
      .then(items => {
        if (!controller.signal.aborted) setGames(items)
      })
      .catch(err => {
        if (!controller.signal.aborted) setError(err.message)
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })   
    }
    else{
    gamesApi.getActiveGames(controller.signal)
      .then(items => {
        if (!controller.signal.aborted) setGames(items)
      })
      .catch(err => {
        if (!controller.signal.aborted) setError(err.message)
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })   
    }
     return () => controller.abort()

  }, [reload, archived])

  const library = games ?? []
  const stats = games === null ? null : summarizeGames(library)
  const selected = library.find(game => game.id === selectedId)
  const visible = filterGames(library, {
    search, status, favorites: view === 'favorites', sort, archived
  })
  const disabled = busy || loading

  function refresh() {
    setError('')
    setLoading(true)
    setReload(value => value + 1)
  }

  function navigate(next) {
    setView(next)
    setSelectedId(null)
    setEditing(null)
    setSearch('')
    setStatus('ALL')
  }

  function details(game) {
    setSelectedId(game.id)
    setEditing(null)
  }

  function searchChanged(event) {
    setSearch(event.target.value)
    setSelectedId(null)
    setEditing(null)
    if (!['dashboard', 'library', 'favorites'].includes(view)) {
      setView('library')
    }
  }

  // Only update local state after the server confirms success.
  // Each write returns the full affected game; no redundant GET is required.
  async function mutate(operation, after) {
    if (disabled || games === null) return
    setBusy(true)
    setError('')
    try {
      const result = await operation()
      after(result)
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  function replaceGame(game) {
    setGames(old => old.map(item => item.id === game.id ? game : item))
  }
  
  function save(body) {
    const current = editing?.game
    return mutate(
      () => current ? gamesApi.update(current.id, body) : gamesApi.create(body),
      result => {
        if (current) replaceGame(result)
        else setGames(old => [...old, result])
        setEditing(null)
        setSelectedId(result.id)
      },
    )
  }

  function remove(game) {
    if (!window.confirm(`Delete ${game.title} and all its play sessions?`)) return
    return mutate(() => gamesApi.remove(game.id), () => {
      setGames(old => old.filter(item => item.id !== game.id))
      setSelectedId(null)
    })
  }

  function favorite(game) {
    return mutate(
      () => gamesApi.update(game.id, toRequest({ ...game, favorite: !game.favorite })),
      replaceGame,
    )
  }


  function renderContent() {
    if (games === null) return null

    if (editing) {
      return <GameForm key={editing.game?.id ?? 'new'} initial={editing.game}
        onSave={save} onCancel={() => setEditing(null)} busy={disabled} />
    }

    if (selected) {
      return <GameDetails key={selected.id} game={selected} busy={disabled}
        onBack={() => setSelectedId(null)}
        onEdit={() => setEditing({ game: selected })}
        onDelete={() => remove(selected)}
        onSession={body => mutate(() => gamesApi.addSession(selected.id, body), replaceGame)}
        onEditSession={(id, body) => mutate(() => gamesApi.updateSession(selected.id, id, body), replaceGame)}
        onRemoveSession={id => mutate(() => gamesApi.removeSession(selected.id, id), replaceGame)} />
    }

    if (view === 'sessions') {
      const sessions = library.flatMap(game => game.sessions.map(session => ({ ...session, game })))
        .sort((a, b) => b.playedOn.localeCompare(a.playedOn))
      return <section className="panel">
        <h2>All play sessions</h2>
        {!sessions.length && <p>No sessions yet. Open a game to log one.</p>}
        <ul className="session-list">
          {sessions.map(session => <li key={session.id}>
            <button disabled={disabled} onClick={() => details(session.game)}>{session.game.title}</button>
            <span>{session.playedOn} · {formatTime(session.minutes)}</span>
          </li>)}
        </ul>
      </section>
    }

    if (view === 'reviews') {
      const reviews = library.filter(game => game.review || game.rating)
      return <section className="panel">
        <h2>Personal reviews</h2>
        {!reviews.length && <p>No reviews yet. Edit a game to add one.</p>}
        {reviews.map(game => <article className="review" key={game.id}>
          <button disabled={disabled} className="title-button" onClick={() => details(game)}>{game.title}</button>
          <p className="rating">{game.rating ? `★ ${game.rating}/5` : 'Not rated'}</p>
          <p>{game.review}</p>
        </article>)}
      </section>
    }

    return <>
      {view === 'dashboard' && <Dashboard stats={stats}
        busy={disabled} playing={library.filter(game => game.status === 'PLAYING')}
        onDetails={details} />}
      <div className="collection-header">
        <h2>My collection</h2>
        <label>Sort <select value={sort} onChange={event => setSort(event.target.value)}>
          <option value="title">Title A–Z</option>
          <option value="time">Most played</option>
        </select></label>
      </div>
      <div className="filters" aria-label="Filter by status">
          {filters.map(([id, label]) =>{
              const isChosen = id === 'ARCHIVED' ? archived : !archived && status === id
              return (<button key={id}                  
                className={ isChosen ? 'chosen' : ''} aria-pressed={isChosen}
                onClick={() => setArchived(id === 'ARCHIVED') ?? setStatus(id)}>{label}
              </button>
          )}        
        )}
      </div>
      {!loading && !error && !visible.length &&
        <p className="panel muted">No matching games. Add a game or change your filters.</p>}
      <div className="game-grid">
        {visible.map(game => <GameCard key={game.id} game={game}
          onDetails={details} onFavorite={favorite} busy={disabled} />)}
      </div>
    </>
  }

  return <div className="layout">
    <Sidebar view={view} busy={busy} onNavigate={navigate} />
    <main className="main">
      <header className="topbar">
        <input aria-label="Search games" placeholder="Search your games…"
          value={search} onChange={searchChanged} disabled={busy} />
        <button disabled={disabled} onClick={refresh}>Refresh</button>
        <button className="primary" disabled={disabled || games === null}
          onClick={() => setEditing({ game: null })}>+ Add game</button>
      </header>
      <h1>{headings[view]}</h1>
      <p className="muted">Track your collection, playtime and reviews.</p>
      {error && <div className="error" role="alert">
        {error} <button disabled={disabled} onClick={refresh}>Retry loading</button>
      </div>}
      {loading && <p role="status" className="muted">Loading library…</p>}
      {renderContent()}
    </main>
  </div>
}
