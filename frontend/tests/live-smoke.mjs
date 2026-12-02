import assert from 'node:assert/strict'
import { randomUUID } from 'node:crypto'

const direct = 'http://127.0.0.1:8080'
const frontend = 'http://127.0.0.1:5173'
const prefix = `GameVault smoke ${randomUUID()}`
const yesterday = new Date()
yesterday.setDate(yesterday.getDate() - 1)
const safeDate = `${yesterday.getFullYear()}-${String(yesterday.getMonth()+1).padStart(2,'0')}-${String(yesterday.getDate()).padStart(2,'0')}`
let id

async function request(origin, path, status, method = 'GET', body) {
  const response = await fetch(origin + path, {
    method,
    signal: AbortSignal.timeout(15000),
    ...(body === undefined ? {} : {
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    }),
  })
  const text = await response.text()
  assert.equal(response.status, status, `${method} ${path}: ${text}`)
  return text ? JSON.parse(text) : undefined
}

async function page(path, marker) {
  const response = await fetch(frontend + path, { signal: AbortSignal.timeout(15000) })
  assert.equal(response.status, 200, path)
  assert.ok((await response.text()).includes(marker), `Unexpected HTML at ${path}`)
}

try {
  assert.equal((await request(direct, '/actuator/health', 200)).status, 'UP')
  await page('/', '/src/main.jsx')
  const entry = await fetch(`${frontend}/src/main.jsx`, { signal: AbortSignal.timeout(15000) })
  assert.equal(entry.status, 200, 'Main JavaScript entry must be served')
  assert.match(entry.headers.get('content-type') ?? '', /javascript/, 'Main entry must be JavaScript, not fallback HTML')
  assert.ok(Array.isArray(await request(frontend, '/api/games', 200)))

  const body = {
    title: prefix, platform: 'PC', genre: 'RPG', description: 'Smoke test',
    status: 'PLAYING', favorite: false, progress: 25, rating: 4, review: 'Test',
  }
  const created = await request(frontend, '/api/games', 201, 'POST', body)
  id = created.id
  assert.ok(Number.isSafeInteger(id) && id > 0, 'Missing generated game ID')
  assert.equal((await request(direct, `/api/games/${id}`, 200)).title, prefix)
  const withSession = await request(frontend, `/api/games/${id}/sessions`, 200, 'POST', {
    playedOn: safeDate, minutes: 90,
  })
  const sessionId = withSession.sessions[0].id
  assert.ok(Number.isSafeInteger(sessionId) && sessionId > 0)
  assert.equal(withSession.totalMinutes, 90)

  const updated = await request(frontend, `/api/games/${id}`, 200, 'PUT', {
    ...body, title: `${prefix} updated`, progress: 60, favorite: true,
  })
  assert.equal(updated.id, id)
  const saved = await request(direct, `/api/games/${id}`, 200)
  assert.equal(saved.title, `${prefix} updated`)
  assert.equal(saved.progress, 60)
  assert.equal(saved.favorite, true)
  assert.equal(saved.sessions[0].id, sessionId)
  assert.equal(saved.totalMinutes, 90)

  for (const invalid of [
    { ...body, status: 'COMPLETED', progress: 60 },
    { ...body, title: '' },
    { ...body, rating: 6 },
  ]) {
    await request(frontend, `/api/games/${id}`, 400, 'PUT', invalid)
  }
  await request(frontend, `/api/games/${id}/sessions`, 400, 'POST', {
    playedOn: safeDate, minutes: 0,
  })
  const tomorrow = new Date()
  tomorrow.setDate(tomorrow.getDate() + 2)
  const future = `${tomorrow.getFullYear()}-${String(tomorrow.getMonth()+1).padStart(2,'0')}-${String(tomorrow.getDate()).padStart(2,'0')}`
  await request(frontend, `/api/games/${id}/sessions`, 400, 'POST', {
    playedOn: future, minutes: 30,
  })
  assert.deepEqual(await request(direct, `/api/games/${id}`, 200), saved)
  const removed = await request(frontend, `/api/games/${id}/sessions/${sessionId}`, 200, 'DELETE')
  assert.equal(removed.totalMinutes, 0)
  assert.equal(removed.sessions.length, 0)
  await request(frontend, `/api/games/${id}/sessions`, 200, 'POST', {
    playedOn: safeDate, minutes: 15,
  })
  const stats = await request(frontend, '/api/statistics', 200)
  assert.ok(stats.totalGames >= 1 && stats.totalMinutes >= 15)
  await request(frontend, `/api/games/${id}`, 204, 'DELETE')
  await request(direct, `/api/games/${id}`, 404)
  id = undefined
  console.log('PASS: HTML, direct/proxied API, create/read/update, validation, sessions and delete')
} finally {
  if (Number.isSafeInteger(id) && id > 0) {
    // Clean up only the game this run created. Never delete an unrelated row.
    const current = await fetch(`${direct}/api/games/${id}`, { signal: AbortSignal.timeout(15000) }).catch(() => null)
    const record = current?.ok ? await current.json().catch(() => null) : null
    if (typeof record?.title === 'string' && record.title.startsWith(prefix)) {
      try {
        await request(direct, `/api/games/${id}`, 204, 'DELETE')
      } catch (error) {
        console.warn(`Cleanup failed for test game ${id} (${prefix}): ${error.message}`)
      }
    } else if (current?.status !== 404) {
      console.warn(`Cleanup not confirmed; inspect test game ${id} (${prefix}) manually.`)
    }
  }
}
