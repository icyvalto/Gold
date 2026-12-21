import { useState } from 'react'
import { GOOGLE_LOGIN_URL, LOGIN_ERRORS } from '../api'

// Reads ?loginError=CODE once, then removes it from the address bar so a refresh doesn't show it again.
function readLoginError() {
  const params = new URLSearchParams(window.location.search)
  const code = params.get('loginError')
  if (!code) return ''
  window.history.replaceState(null, '', window.location.pathname)
  return LOGIN_ERRORS[code] || LOGIN_ERRORS.failed
}

export default function Login() {
  const [error] = useState(readLoginError)

  return (
    <div className="center login">
      <h1 className="logo big">GOLD</h1>
      <p className="muted">How far can your luck take you?</p>
      <ul className="login-list">
        <li>🎲 Dice Roll</li>
        <li>📦 Case Opening</li>
        <li>🃏 Pick 5 Cards</li>
      </ul>
      {error && (
        <div className="alert error" role="alert">
          <strong>Couldn't log you in.</strong> {error}
        </div>
      )}
      <a className="btn primary" href={GOOGLE_LOGIN_URL}>Sign in with Google</a>
      <p className="muted small">Points are virtual only. No real money is involved.</p>
    </div>
  )
}
