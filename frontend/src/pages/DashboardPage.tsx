import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { api } from '../api'
import { useQueueLive } from '../useQueueLive'
import { getRole } from '../auth'
import QrCard from '../QrCard'

type Queue = { id: string; name: string; status: string }
type Counter = { id: string; name: string; active: boolean }
type Token = { tokenId: string; tokenNumber: number; customerName: string; status: string }

export default function DashboardPage() {
  const navigate = useNavigate()
  const [queues, setQueues] = useState<Queue[]>([])
  const [queueId, setQueueId] = useState('')
  const [counters, setCounters] = useState<Counter[]>([])
  const [counterId, setCounterId] = useState('')
  const [tokens, setTokens] = useState<Token[]>([])
  const [newName, setNewName] = useState('')
  const [minutes, setMinutes] = useState('10')
  const [error, setError] = useState('')
  const role = getRole()
  const isAdmin = role === 'BUSINESS_ADMIN'
  const queue = queues.find((q) => q.id === queueId)

  const loadQueues = useCallback(() => {
    api<Queue[]>('/queues')
      .then((list) => {
        setQueues(list)
        setQueueId((current) => current || list[0]?.id || '')
      })
      .catch((e: Error) => setError(e.message))
  }, [])

  const loadTokens = useCallback(() => {
    if (!queueId) {
      return
    }

    api<Token[]>(`/queues/${queueId}/tokens`)
      .then(setTokens)
      .catch((e: Error) => setError(e.message))
  }, [queueId])

  useEffect(() => {
    if (role) {
      loadQueues()
    }
  }, [role, loadQueues])

  useEffect(() => {
    if (!queueId) {
      return
    }

    api<Counter[]>(`/queues/${queueId}/counters`)
      .then((list) => {
        const active = list.filter((c) => c.active)
        setCounters(active)
        setCounterId(active[0]?.id ?? '')
      })
      .catch((e: Error) => setError(e.message))
  }, [queueId])

  useQueueLive(queueId || undefined, loadTokens)

  async function act(path: string) {
    setError('')

    try {
      await api(`/queues/${queueId}${path}`, { method: 'POST' })
      loadTokens()
      loadQueues()
    } catch (e) {
      setError((e as Error).message)
    }
  }

  async function createQueue(event: FormEvent) {
    event.preventDefault()
    setError('')

    try {
      const created = await api<Queue>('/queues', {
        method: 'POST',
        body: JSON.stringify({ name: newName, averageServiceMinutes: Number(minutes) }),
      })
      setNewName('')
      setQueueId(created.id)
      loadQueues()
    } catch (e) {
      setError((e as Error).message)
    }
  }

  function logout() {
    sessionStorage.removeItem('jwt')
    navigate('/login')
  }

  if (!role) {
    return <Navigate to="/login" replace />
  }

  return (
    <main className="page">
      <div className="flex justify-between">
        {isAdmin ? (
          <div className="flex gap-3 text-indigo-600">
            <Link to="/staff">Staff</Link>
            <Link to="/settings">Settings</Link>
            <Link to="/analytics">Analytics</Link>
          </div>
        ) : <span />}
        <button className="btn-light" onClick={logout}>Logout</button>
      </div>
      {isAdmin && (
        <form className="card" onSubmit={createQueue}>
          <input className="input" placeholder="Nayi queue, jaise General OPD" required value={newName}
                 onChange={(e) => setNewName(e.target.value)} />
          <label className="block text-sm text-slate-600">
            Ek customer mein kitne minute lagte hain?
            <input className="input" type="number" min={1} max={240} required value={minutes}
                   onChange={(e) => setMinutes(e.target.value)} />
          </label>
          <button className="btn w-full">Queue banao</button>
        </form>
      )}
      {error && <p className="text-red-600">{error}</p>}
      {queueId && (
        <>
          <select className="input" value={queueId} onChange={(e) => setQueueId(e.target.value)}>
            {queues.map((q) => <option key={q.id} value={q.id}>{q.name} ({q.status})</option>)}
          </select>
          <select className="input" value={counterId} onChange={(e) => setCounterId(e.target.value)}>
            {counters.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
          </select>
          <button className="btn w-full" disabled={!counterId}
                  onClick={() => act(`/counters/${counterId}/call-next`)}>Call next</button>
          <div className="flex gap-2">
            {queue?.status === 'OPEN'
              ? <button className="btn-light" onClick={() => act('/pause')}>Pause</button>
              : <button className="btn-light" onClick={() => act('/resume')}>Resume</button>}
            <button className="btn-light" onClick={() => act('/close')}>Close</button>
            <a className="btn-light" href={`/join/${queueId}`} target="_blank">Join page</a>
          </div>
        </>
      )}
  {queueId && <QrCard key={queueId} queueId={queueId} />}
      {tokens.map((t) => (
        <div key={t.tokenId} className="card">
          <p className="font-semibold">#{t.tokenNumber} {t.customerName}: {t.status}</p>
          {t.status === 'CALLED' && (
            <div className="flex gap-2">
              <button className="btn" onClick={() => act(`/tokens/${t.tokenId}/serve`)}>Served</button>
              <button className="btn-light" onClick={() => act(`/tokens/${t.tokenId}/skip`)}>Skip</button>
            </div>
          )}
          {t.status === 'SKIPPED' && (
            <button className="btn-light"
                    onClick={() => act(`/counters/${counterId}/tokens/${t.tokenId}/recall`)}>Recall</button>
          )}
        </div>
      ))}
    </main>
  )
}