import { useState } from 'react'
import { api, fmt, ITEM_NAMES, RARITY_COLORS } from '../api'
import RarityTag from '../components/RarityTag'
import SourceNote from '../components/SourceNote'

const CARD_COST = 100 // must match GameRules.CARD_COST

export default function Cards({ me, refresh }) {
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [useFree, setUseFree] = useState(false)

  const pick = async (index) => {
    if (busy || result) return
    setError('')
    setBusy(true)
    try {
      const r = await api.pickCard(index, useFree)
      setResult(r)
      await refresh()
      if (me.inventory.FREE_CARD <= 1) setUseFree(false)
    } catch (e) {
      setError(e.message)
    } finally {
      setBusy(false)
    }
  }

  const canPlay = useFree ? me.inventory.FREE_CARD > 0 : me.points >= CARD_COST

  return (
    <section className="card">
      <h2>🃏 Pick 5 Cards</h2>
      <p className="muted">
        Pay {CARD_COST} points and pick one of five face-down cards. After you pick, all five are revealed.
      </p>
      <label className="checkbox">
        <input type="checkbox" checked={useFree} disabled={me.inventory.FREE_CARD === 0}
          onChange={(e) => setUseFree(e.target.checked)} />
        Use a Free Card Pick ({me.inventory.FREE_CARD} owned)
      </label>

      <div className="cards">
        {[0, 1, 2, 3, 4].map((i) => {
          const card = result?.cards?.[i]
          const picked = result?.pickedIndex === i
          return (
            <button key={i}
              className={`playing-card ${card ? 'revealed' : ''} ${picked ? 'picked' : ''} ${result && !picked ? 'dim' : ''}`}
              style={card ? { borderColor: RARITY_COLORS[card.rarity] } : undefined}
              onClick={() => pick(i)}
              disabled={busy || !!result || !canPlay}>
              {card ? (
                <>
                  <RarityTag rarity={card.rarity} />
                  <span className="card-points">{fmt(card.points)}</span>
                </>
              ) : (
                <span className="card-back">?</span>
              )}
            </button>
          )
        })}
      </div>

      {!canPlay && !result && <p className="error">Not enough points. The Dice Roll is free!</p>}
      {error && <p className="error">{error}</p>}

      {result && (
        <div className="result" style={{ borderColor: RARITY_COLORS[result.rarity] }}>
          <p>You picked <RarityTag rarity={result.rarity} /> for <strong>{fmt(result.pointsWon)} pts</strong></p>
          {result.itemWon && <p>Bonus item: <strong>{ITEM_NAMES[result.itemWon]}</strong>!</p>}
          <SourceNote source={result.randomSource} />
          <button className="btn primary" onClick={() => setResult(null)}>Play again</button>
        </div>
      )}
    </section>
  )
}
