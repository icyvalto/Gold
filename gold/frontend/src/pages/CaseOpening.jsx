import { useState } from 'react'
import { api, fmt, ITEM_NAMES, RARITY_COLORS } from '../api'
import RarityTag from '../components/RarityTag'
import SourceNote from '../components/SourceNote'

const CASE_COST = 100 // must match GameRules.CASE_COST
const ODDS = [
  ['COMMON', '65%'], ['UNCOMMON', '22%'], ['RARE', '9%'], ['EPIC', '3%'], ['LEGENDARY', '1%'],
]
const RARITIES = ODDS.map(([r]) => r)

export default function CaseOpening({ me, refresh }) {
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')
  const [spinning, setSpinning] = useState(false)
  const [flash, setFlash] = useState('COMMON')

  const open = async (useFree) => {
    setError('')
    setResult(null)
    setSpinning(true)
    // Flash random colors while we wait, just for show. The real result comes from the backend.
    const id = setInterval(() => setFlash(RARITIES[Math.floor(Math.random() * RARITIES.length)]), 90)
    try {
      const r = await api.openCase(useFree)
      await new Promise((res) => setTimeout(res, 1200))
      setResult(r)
      await refresh()
    } catch (e) {
      setError(e.message)
    } finally {
      clearInterval(id)
      setSpinning(false)
    }
  }

  const shown = result ? result.rarity : flash
  return (
    <section className="card narrow">
      <h2>📦 Case Opening</h2>
      <p className="muted">Each case costs {CASE_COST} points. No cooldown.</p>

      <div className="odds">
        {ODDS.map(([r, pct]) => (
          <span key={r} style={{ color: RARITY_COLORS[r] }}>{r} {pct}</span>
        ))}
      </div>

      <div className={`case-box ${spinning ? 'spinning' : ''}`}
        style={{ borderColor: RARITY_COLORS[shown], boxShadow: `0 0 30px ${RARITY_COLORS[shown]}55` }}>
        {spinning ? '📦' : result ? <RarityTag rarity={result.rarity} /> : '📦'}
      </div>

      <div className="row">
        <button className="btn primary" onClick={() => open(false)} disabled={spinning || me.points < CASE_COST}>
          Open case ({CASE_COST} pts)
        </button>
        <button className="btn" onClick={() => open(true)} disabled={spinning || me.inventory.FREE_CASE === 0}>
          Use Free Case ({me.inventory.FREE_CASE})
        </button>
      </div>

      {error && <p className="error">{error}</p>}
      {result && !spinning && (
        <div className="result" style={{ borderColor: RARITY_COLORS[result.rarity] }}>
          <p>You got <RarityTag rarity={result.rarity} /> worth <strong>{fmt(result.pointsWon)} pts</strong></p>
          {result.itemWon && <p>Bonus item: <strong>{ITEM_NAMES[result.itemWon]}</strong>!</p>}
          <SourceNote source={result.randomSource} />
        </div>
      )}
    </section>
  )
}
