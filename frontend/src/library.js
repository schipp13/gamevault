export const blankGame = {
  title: '', platform: 'PC', genre: '', description: '',
  status: 'BACKLOG', favorite: false, progress: 0, rating: '', review: '',
  purchaseInfo: { purchasedOn: '', purchasedFrom: '', purchasePrice: '', purchaseStatus: '' }, archived: false,
}
export const statusLabel = { BACKLOG: 'Backlog', PLAYING: 'Playing', COMPLETED: 'Completed' }
// Copy only editable values into form state, not identity or session history.
export function toForm(game) {
  if (!game) return { ...blankGame }
  return { ...toRequest(game), rating: game.rating ?? ''}
}

export function summarizeGames(games) {
  return {
    totalGames: games.length,
    totalMinutes: games.reduce((sum, game) => sum + game.totalMinutes, 0),
    favorites: games.filter(game => game.favorite).length,
  }
}

export function toRequest(game) {
  if((game.purchaseInfo?.purchasePrice !== null || game.purchaseInfo?.purchasePrice !== '')  &&  Number(game.purchaseInfo?.purchasePrice) > 0){
    game.purchaseInfo.purchaseStatus = 'paid';
  }
  else if((game.purchaseInfo?.purchasePrice === null || game.purchaseInfo?.purchasePrice === '') && (game.purchaseInfo?.purchasedFrom === null || game.purchaseInfo?.purchasedFrom === '')){    
    game.purchaseInfo.purchaseStatus = 'unknown';
  }

  return {
    title: game.title.trim(), platform: game.platform.trim(), genre: game.genre.trim(),
    description: game.description ?? '', status: game.status, favorite: game.favorite,
    progress: Number(game.progress), rating: game.rating == null || game.rating === '' ? null : Number(game.rating),
    review: game.review ?? '', purchaseInfo: {
      purchasedOn: game.purchaseInfo?.purchasedOn ?? '',
      purchasedFrom: game.purchaseInfo?.purchasedFrom ?? '',
      purchasePrice: game.purchaseInfo?.purchasePrice == null || game.purchaseInfo?.purchasePrice === '' ? null : Number(game.purchaseInfo?.purchasePrice),
      purchaseStatus: game.purchaseInfo?.purchaseStatus ?? ''
    },
    archived: game.archived
  }
}

export function filterGames(games, { search = '', status = 'ALL', favorites = false, sort = 'title', archived = false } = {}) {
  const term = search.trim().toLowerCase()
  return games.filter(g => g.archived === archived && (!favorites || g.favorite) &&
    (archived || status === 'ALL' || g.status === status) &&
    `${g.title} ${g.platform} ${g.genre}`.toLowerCase().includes(term))
    .sort((a, b) => sort === 'time' ? b.totalMinutes - a.totalMinutes : a.title.localeCompare(b.title))
   
}

export function formatTime(minutes) {
  return `${Math.floor(minutes / 60)}h ${minutes % 60}m`
}

export function todayLocal() {
  const now = new Date()
  return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-${String(now.getDate()).padStart(2, '0')}`
}
