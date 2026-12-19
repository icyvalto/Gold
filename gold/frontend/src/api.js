// Small helper around fetch() for talking to the Spring Boot backend.

export const BACKEND_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080'

// Full page redirect: Google login has to happen on the backend, not through fetch.
export const GOOGLE_LOGIN_URL = `${BACKEND_URL}/oauth2/authorization/google`

export class ApiError extends Error {
  constructor(message, status) {
    super(message)
    this.status = status
  }
}

async function request(method, path, body) {
  const res = await fetch(path, {
    method,
    credentials: 'include',
    headers: body ? { 'Content-Type': 'application/json' } : undefined,
    body: body ? JSON.stringify(body) : undefined,
  })
  if (!res.ok) {
    let message = `Request failed (${res.status})`
    try {
      const data = await res.json()
      if (data.error) message = data.error
    } catch {
      /* response had no JSON body */
    }
    throw new ApiError(message, res.status)
  }
  const text = await res.text()
  return text ? JSON.parse(text) : null
}

export const api = {
  me: () => request('GET', '/api/me'),
  history: () => request('GET', '/api/history'),
  leaderboard: () => request('GET', '/api/leaderboard'),
  logout: () => request('POST', '/api/logout'),

  diceStatus: () => request('GET', '/api/dice/status'),
  rollDice: (range, guess) => request('POST', '/api/dice/roll', { range, guess }),
  useDiceReset: () => request('POST', '/api/dice/reset'),

  openCase: (useFree) => request('POST', '/api/case/open', { useFree }),
  pickCard: (cardIndex, useFree) => request('POST', '/api/cards/pick', { cardIndex, useFree }),

  // Admin Dashboard (the backend only allows these for ADMIN users)
  adminStats: () => request('GET', '/api/admin/stats'),
  adminUsers: () => request('GET', '/api/admin/users'),
  adminSetRole: (id, role) => request('PUT', `/api/admin/users/${id}/role`, { role }),
  adminSetPoints: (id, points) => request('PUT', `/api/admin/users/${id}/points`, { points }),
  adminDeleteUser: (id) => request('DELETE', `/api/admin/users/${id}`),
}

// Messages for ?loginError=CODE, which the backend adds when a Google login fails.
export const LOGIN_ERRORS = {
  cancelled: 'Login was cancelled. Click "Sign in with Google" to try again.',
  email_not_verified: "Your Google account's email isn't verified, so it can't be used to log in.",
  missing_profile: "Google didn't send your account details. Please try again.",
  config: "Login isn't set up correctly on the server (Google client ID or secret). Please tell the admin.",
  server: 'The server could not save your account. Check that MySQL is running, then try again.',
  failed: 'Login failed. Please try again, or use a Google account that has been added as a test user.',
}

export const RARITY_COLORS = {
  COMMON: '#9ca3af',
  UNCOMMON: '#22c55e',
  RARE: '#3b82f6',
  EPIC: '#a855f7',
  LEGENDARY: '#f5b301',
}

export const ITEM_NAMES = {
  DICE_RESET: 'Dice Reset',
  FREE_CASE: 'Free Case',
  FREE_CARD: 'Free Card Pick',
}

export const fmt = (n) => Number(n).toLocaleString()
