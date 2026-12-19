import { RARITY_COLORS } from '../api'

export default function RarityTag({ rarity }) {
  if (!rarity) return <span className="muted">-</span>
  return (
    <span className="rarity" style={{ color: RARITY_COLORS[rarity], borderColor: RARITY_COLORS[rarity] }}>
      {rarity}
    </span>
  )
}
