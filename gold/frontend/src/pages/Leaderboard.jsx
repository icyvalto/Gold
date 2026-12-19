import { useEffect, useState } from 'react'
import { api, fmt } from '../api'

export default function Leaderboard({ me }) {
  const [rows, setRows] = useState([])
  const [error, setError] = useState('')

  useEffect(() => {
    api.leaderboard().then(setRows).catch((e) => setError(e.message))
  }, [])

  return (
    <section className="card">
      <h2>🏆 Leaderboard</h2>
      {error && <p className="error">{error}</p>}
      <table>
        <thead>
          <tr><th>#</th><th>Player</th><th>Points</th></tr>
        </thead>
        <tbody>
          {rows.map((r) => (
            <tr key={r.rank} className={r.userId === me.id ? 'me' : ''}>
              <td>{r.rank <= 3 ? ['🥇', '🥈', '🥉'][r.rank - 1] : r.rank}</td>
              <td className="player">
                {r.pictureUrl && <img src={r.pictureUrl} alt="" referrerPolicy="no-referrer" />}
                {r.name}
              </td>
              <td>{fmt(r.points)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  )
}
