import { useCallback, useEffect, useState } from 'react'
import { api, fmt } from '../api'

/**
 * Admin Dashboard: summary numbers plus a table of every user.
 * Admins can change a user's role or points, and delete users.
 * They can't demote or delete themselves.
 */
export default function Admin({ me, refresh }) {
  const [stats, setStats] = useState(null)
  const [users, setUsers] = useState([])
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [editing, setEditing] = useState(null) // { id, value } while editing someone's points

  const load = useCallback(async () => {
    try {
      const [s, u] = await Promise.all([api.adminStats(), api.adminUsers()])
      setStats(s)
      setUsers(u)
    } catch (e) {
      setError(e.message)
    }
  }, [])

  useEffect(() => {
    load()
  }, [load])

  // Runs an admin action, shows its result, then reloads the table.
  const run = async (action, successMessage) => {
    setError('')
    setNotice('')
    try {
      await action()
      setNotice(successMessage)
      await load()
      await refresh() // our own points/role may have changed
    } catch (e) {
      setError(e.message)
    }
  }

  const changeRole = (u, role) =>
    run(() => api.adminSetRole(u.id, role), `${u.name} is now ${role === 'ADMIN' ? 'an Admin' : 'a Player'}.`)

  const savePoints = (u) => {
    const value = editing.value.trim()
    if (!/^\d+$/.test(value)) {
      setError('Points must be a whole number of 0 or more.')
      return
    }
    run(() => api.adminSetPoints(u.id, Number(value)), `${u.name} now has ${fmt(value)} points.`)
    setEditing(null)
  }

  const remove = (u) => {
    if (!window.confirm(`Delete ${u.name} (${u.email})? Their points, items and history will be removed. This can't be undone.`)) return
    run(() => api.adminDeleteUser(u.id), `${u.name} was deleted.`)
  }

  return (
    <div className="stack">
      <section className="card">
        <h2>🛡️ Admin Dashboard</h2>
        <p className="muted">Signed in as {me.name} ({me.email}). Manage the users of Gold below.</p>
      </section>

      {stats && (
        <div className="stats">
          <div className="card stat"><span className="muted small">Total users</span><strong>{fmt(stats.totalUsers)}</strong></div>
          <div className="card stat"><span className="muted small">Players</span><strong>{fmt(stats.players)}</strong></div>
          <div className="card stat"><span className="muted small">Admins</span><strong>{fmt(stats.admins)}</strong></div>
          <div className="card stat"><span className="muted small">Games played</span><strong>{fmt(stats.gamesPlayed)}</strong></div>
          <div className="card stat"><span className="muted small">Points in game</span><strong>{fmt(stats.totalPoints)}</strong></div>
        </div>
      )}

      <section className="card">
        <h3>Users</h3>
        {error && <p className="alert error">{error}</p>}
        {notice && <p className="alert success">{notice}</p>}
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>User</th><th>Role</th><th>Points</th><th>Games</th><th>Joined</th><th></th></tr>
            </thead>
            <tbody>
              {users.map((u) => {
                const isMe = u.id === me.id
                return (
                  <tr key={u.id} className={isMe ? 'me' : ''}>
                    <td className="player">
                      {u.pictureUrl && <img src={u.pictureUrl} alt="" referrerPolicy="no-referrer" />}
                      <span>
                        {u.name} {isMe && <span className="muted small">(you)</span>}
                        <br /><span className="muted small">{u.email}</span>
                      </span>
                    </td>
                    <td>
                      <select value={u.role} disabled={isMe} onChange={(e) => changeRole(u, e.target.value)}
                              title={isMe ? "You can't change your own role" : 'Change role'}>
                        <option value="PLAYER">Player</option>
                        <option value="ADMIN">Admin</option>
                      </select>
                    </td>
                    <td>
                      {editing?.id === u.id ? (
                        <span className="inline-edit">
                          <input type="number" min="0" value={editing.value} autoFocus
                                 onChange={(e) => setEditing({ id: u.id, value: e.target.value })} />
                          <button className="link" onClick={() => savePoints(u)}>Save</button>
                          <button className="link" onClick={() => setEditing(null)}>Cancel</button>
                        </span>
                      ) : (
                        <button className="link" title="Edit points"
                                onClick={() => setEditing({ id: u.id, value: String(u.points) })}>
                          {fmt(u.points)} ✏️
                        </button>
                      )}
                    </td>
                    <td>{fmt(u.gamesPlayed)}</td>
                    <td className="muted small">{new Date(u.createdAt).toLocaleDateString()}</td>
                    <td>
                      {!isMe && <button className="link danger" onClick={() => remove(u)}>Delete</button>}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  )
}
