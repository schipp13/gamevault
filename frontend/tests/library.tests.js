import { test } from 'node:test'
import assert from 'node:assert/strict'
import { filterGames, toRequest, toForm, summarizeGames, formatTime } from '../src/library.js'
const games = [
  { id: 1, title: 'Aether', platform: 'PC', genre: 'RPG', favorite: true, status: 'PLAYING', totalMinutes: 90 },
  { id: 2, title: 'Stellar', platform: 'Xbox', genre: 'Space', favorite: false, status: 'BACKLOG', totalMinutes: 0 },
]
test('search and favorite filters combine', () => {
  assert.deepEqual(filterGames(games, { search: 'pc', favorites: true }).map(g => g.id), [1])
  assert.deepEqual(filterGames(games, { search: 'Xbox', favorites: true }), [])
})
test('request strips display-only fields and converts numeric form values', () => {
  const result = toRequest({ ...games[0], progress: '20', rating: '' })
  assert.equal(result.progress, 20)
  assert.equal(result.rating, null)
  assert.equal('id' in result, false)
  assert.equal('totalMinutes' in result, false)
})
test('formats minutes', () => assert.equal(formatTime(90), '1h 30m'))

test('form contains only editable values and handles an unrated game', () => {
  const form = toForm({ ...games[0], progress: 20, rating: null, sessions: [{ id: 2 }] })
  assert.equal(form.rating, '')
  assert.equal('id' in form, false)
  assert.equal('sessions' in form, false)
  assert.equal(toForm(null).status, 'BACKLOG')
})
test('dashboard totals are derived from the current collection', () => {
  assert.deepEqual(summarizeGames(games), { totalGames: 2, totalMinutes: 90, favorites: 1 })
  assert.deepEqual(summarizeGames([]), { totalGames: 0, totalMinutes: 0, favorites: 0 })
})
