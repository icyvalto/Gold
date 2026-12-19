import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api, fmt, ITEM_NAMES } from '../api'
import RarityTag from '../components/RarityTag'

export default function Home({ me }) {
  const [history, setHistory] = useState([])

  useEffect(() => {
    api.history().then(setHistory).catch(() => {})
  }, [me.points])

  return (
    <div className="stack">
      <section className="card">
        <h2>Welcome, {me.name}!</h2>
        <p className="huge">{fmt(me.points)} <span className="muted">points</span></p>
      </section>

      <div className="grid3">
        <Link to="/dice" className="card game-tile">
          <h3>🎲 Dice Roll</h3>
          <p className="muted">Free. {me.dice.rollsLeft} of 5 rolls left.</p>
        </Link>
        <Link to="/case" className="card game-tile">
          <h3>📦 Case Opening</h3>
          <p className="muted">100 pts per case. No cooldown.</p>
        </Link>
        <Link to="/cards" className="card game-tile">
          <h3>🃏 Pick 5 Cards</h3>
          <p className="muted">100 pts per pick. Choose wisely.</p>
        </Link>
      </div>

      <section className="card">
        <h3>Inventory</h3>
        <div className="inventory">
          {Object.entries(me.inventory).map(([type, qty]) => (
            <div key={type} className={`item ${qty === 0 ? 'empty' : ''}`}>
              <strong>{qty}</strong> {ITEM_NAMES[type]}
            </div>
          ))}
        </div>
        <p className="muted small">Win utility items from Uncommon drops in Case Opening and Pick 5 Cards.</p>
      </section>

      <section className="card">
        <h3>Recent plays</h3>
        {history.length === 0 ? (
          <p className="muted">No plays yet. Go try your luck!</p>
        ) : (
          <table>
            <thead>
              <tr><th>Game</th><th>Rarity</th><th>Points</th><th>Details</th></tr>
            </thead>
            <tbody>
              {history.map((h, i) => (
                <tr key={i}>
                  <td>{h.game}</td>
                  <td><RarityTag rarity={h.rarity} /></td>
                  <td>+{fmt(h.pointsWon)}</td>
                  <td className="muted">{h.detail}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </div>
  )
}
