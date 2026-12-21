async function request(path, { method = 'GET', body, signal } = {}) {
  const response = await fetch(path, {
    method, signal: signal ? AbortSignal.any([signal, AbortSignal.timeout(15000)]) : AbortSignal.timeout(15000),
    ...(body === undefined ? {} : {
      headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(body),
    }),
  })
  if (!response.ok) {
    const problem = (await response.json().catch(() => null)) ?? {}
    const fields = Object.values(problem.errors ?? {}).join('; ')
    throw new Error([problem.detail ?? `Request failed (${response.status})`, fields].filter(Boolean).join(' '))
  }
  if (response.status === 204) return undefined
  return response.json()
}
const base = '/api/games'
export const gamesApi = {
  list: signal => request(base, { signal }),
  get: id => request(`${base}/${id}`),
  stats: signal => request('/api/statistics', { signal }),
  create: body => request(base, { method: 'POST', body }),
  update: (id, body) => request(`${base}/${id}`, { method: 'PUT', body }),
  remove: id => request(`${base}/${id}`, { method: 'DELETE' }),
  addSession: (id, body) => request(`${base}/${id}/sessions`, { method: 'POST', body }),
  updateSession: (id, sessionId, body) => request(`${base}/${id}/sessions/${sessionId}`, { method: 'PUT', body }),
  removeSession: (id, sessionId) => request(`${base}/${id}/sessions/${sessionId}`, { method: 'DELETE' }),
  getActiveGames: signal => request (`${base}/active`, { signal }),
  getArchivedGames: signal => request(`${base}/archived`, { signal })
}
