import { useCallback, useEffect, useState } from 'react'
import { Link, NavLink, Navigate, Route, Routes } from 'react-router-dom'
import { api, fmt } from './api'
import Login from './pages/Login'
import Home from './pages/Home'
import Dice from './pages/Dice'
import CaseOpening from './pages/CaseOpening'
import Cards from './pages/Cards'
import Leaderboard from './pages/Leaderboard'
import Admin from './pages/Admin'

// Shown when a logged-in user opens a page their role can't use (e.g. a player opening /admin).
function AccessDenied() {
  return (
    <section className="card narrow">
      <h2>⛔ Access denied</h2>
      <p className="muted">This page is for admins only.</p>
      <Link to="/" className="btn">Back to Home</Link>
    </section>
  )
}

// Frontend role check. The backend checks the role again on every /api/admin call.
function AdminOnly({ me, children }) {
  return me.role === 'ADMIN' ? children : <AccessDenied />
}

export default function App() {
  const [me, setMe] = useState(null)
  const [loading, setLoading] = useState(true)

  // Reload the user's points, role, items and dice status from the backend.
  const refresh = useCallback(async () => {
    try {
      setMe(await api.me())
    } catch {
      setMe(null) // 401 = not logged in
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    refresh()
  }, [refresh])

  const logout = async () => {
    await api.logout().catch(() => {})
    setMe(null)
    window.history.replaceState(null, '', '/')
  }

  if (loading) return <div className="center muted">Loading…</div>
  if (!me) return <Login />

  const isAdmin = me.role === 'ADMIN'

  return (
    <div className="app">
      <header className="topbar">
        <span className="logo">GOLD</span>
        <nav>
          <NavLink to="/" end>Home</NavLink>
          <NavLink to="/dice">Dice Roll</NavLink>
          <NavLink to="/case">Case Opening</NavLink>
          <NavLink to="/cards">Pick 5 Cards</NavLink>
          <NavLink to="/leaderboard">Leaderboard</NavLink>
          {isAdmin && <NavLink to="/admin" className="admin-link">Admin Dashboard</NavLink>}
        </nav>
        <div className="user">
          <span className={`role-badge ${isAdmin ? 'admin' : ''}`}>{isAdmin ? 'Admin' : 'Player'}</span>
          <span className="points">{fmt(me.points)} pts</span>
          {me.pictureUrl && <img src={me.pictureUrl} alt="" referrerPolicy="no-referrer" />}
          <button className="link" onClick={logout}>Log out</button>
        </div>
      </header>

      <main>
        <Routes>
          <Route path="/" element={<Home me={me} />} />
          <Route path="/dice" element={<Dice me={me} refresh={refresh} />} />
          <Route path="/case" element={<CaseOpening me={me} refresh={refresh} />} />
          <Route path="/cards" element={<Cards me={me} refresh={refresh} />} />
          <Route path="/leaderboard" element={<Leaderboard me={me} />} />
          <Route path="/admin" element={<AdminOnly me={me}><Admin me={me} refresh={refresh} /></AdminOnly>} />
          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </main>
    </div>
  )
}
