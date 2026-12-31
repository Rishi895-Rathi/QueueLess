import { Link, Navigate, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { getRole } from './auth'

const AREAS = {
  SUPER_ADMIN: { title: 'Super Admin', color: 'bg-slate-900', links: [] as string[][] },
  BUSINESS_ADMIN: {
    title: 'Owner',
    color: 'bg-indigo-700',
    links: [['/owner', 'Live queue'], ['/owner/queues', 'Queues & QR'], ['/owner/team', 'Staff'],
      ['/owner/settings', 'Settings'], ['/owner/analytics', 'Analytics']],
  },
  STAFF: { title: 'Staff desk', color: 'bg-emerald-700', links: [] as string[][] },
}

export function Home() {
  const role = getRole()

  if (role === 'SUPER_ADMIN') {
    return <Navigate to="/admin" replace />
  }

  if (role === 'BUSINESS_ADMIN') {
    return <Navigate to="/owner" replace />
  }

  if (role === 'STAFF') {
    return <Navigate to="/staff" replace />
  }

  return <Navigate to="/login" replace />
}

export default function Layout({ role }: { role: keyof typeof AREAS }) {
  const navigate = useNavigate()
  const area = AREAS[role]

  if (getRole() !== role) {
    return <Home />
  }

  function logout() {
    sessionStorage.removeItem('jwt')
    navigate('/login')
  }

  return (
    <>
      <header className={`${area.color} space-y-2 p-4 text-white`}>
        <div className="flex justify-between font-bold">
          <Link to="/dashboard">QueueLess: {area.title}</Link>
          {role !== 'SUPER_ADMIN' && <button onClick={logout}>Logout</button>}
        </div>
        <nav className="flex flex-wrap gap-3 text-sm">
          {area.links.map(([to, label]) => (
            <NavLink key={to} to={to} end className={({ isActive }) => (isActive ? 'underline' : 'opacity-75')}>
              {label}
            </NavLink>
          ))}
        </nav>
      </header>
      <Outlet />
    </>
  )
}