import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const linkClass = ({ isActive }) =>
  `rounded-md px-3 py-2 text-sm font-medium transition ${
    isActive ? 'bg-slate-900 text-white' : 'text-slate-700 hover:bg-slate-200'
  }`

export default function Navbar() {
  const { user, isAuthenticated, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = () => {
    logout()
    navigate('/login')
  }

  return (
    <header className="border-b bg-white/90 shadow-sm backdrop-blur">
      <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-3 p-4">
        <Link to="/dashboard" className="text-lg font-bold tracking-tight">
          Incident Evidence Locker
        </Link>
        <nav className="flex flex-wrap gap-2">
          <NavLink className={linkClass} to="/dashboard">Dashboard</NavLink>
          <NavLink className={linkClass} to="/incidents">Incidents</NavLink>
          <NavLink className={linkClass} to="/incidents/new">Create</NavLink>
          {!isAuthenticated ? (
            <NavLink className={linkClass} to="/login">Login</NavLink>
          ) : (
            <button onClick={handleLogout} className="rounded-md bg-slate-100 px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-200">
              Logout{user?.name ? ` (${user.name})` : ''}
            </button>
          )}
        </nav>
      </div>
    </header>
  )
}
