import { GOOGLE_LOGIN_URL } from '../api'

export default function Login() {
  return (
    <div className="center login">
      <h1 className="logo big">GOLD</h1>
      <p className="muted">How far can your luck take you?</p>
      <ul className="login-list">
        <li>🎲 Dice Roll</li>
        <li>📦 Case Opening</li>
        <li>🃏 Pick 5 Cards</li>
      </ul>
      <a className="btn primary" href={GOOGLE_LOGIN_URL}>Sign in with Google</a>
      <p className="muted small">Points are virtual only. No real money is involved.</p>
    </div>
  )
}
