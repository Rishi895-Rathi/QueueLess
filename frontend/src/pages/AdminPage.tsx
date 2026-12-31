import { useCallback, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api'

type Business = { id: string; name: string; category: string; status: string }
type Stats = { totalBusinesses: number; activeBusinesses: number; totalQueues: number; totalTokens: number }

export default function AdminPage() {
  const navigate = useNavigate()
  const [businesses, setBusinesses] = useState<Business[]>([])
  const [stats, setStats] = useState<Stats | null>(null)
  const [error, setError] = useState('')

  const load = useCallback(() => {
    Promise.all([api<Business[]>('/admin/businesses'), api<Stats>('/admin/stats')])
      .then(([list, totals]) => {
        setBusinesses(list)
        setStats(totals)
      })
      .catch((e: Error) => setError(e.message))
  }, [])

  useEffect(() => {
    load()
  }, [load])

  async function toggle(business: Business) {
    const action = business.status === 'ACTIVE' ? 'deactivate' : 'activate'

    try {
      await api(`/admin/businesses/${business.id}/${action}`, { method: 'POST' })
      load()
    } catch (e) {
      setError((e as Error).message)
    }
  }

  function logout() {
    sessionStorage.removeItem('jwt')
    navigate('/login')
  }

  return (
    <main className="page">
      <button className="btn-light" onClick={logout}>Logout</button>
      {error && <p className="text-red-600">{error}</p>}
      {stats && (
        <p className="card">
          Businesses: {stats.activeBusinesses}/{stats.totalBusinesses} active,
          Queues: {stats.totalQueues}, Tokens: {stats.totalTokens}
        </p>
      )}
      {businesses.map((b) => (
        <div key={b.id} className="card">
          <p>{b.name} ({b.category}): {b.status}</p>
          <button className="btn-light" onClick={() => toggle(b)}>
            {b.status === 'ACTIVE' ? 'Deactivate' : 'Activate'}
          </button>
        </div>
      ))}
    </main>
  )
}