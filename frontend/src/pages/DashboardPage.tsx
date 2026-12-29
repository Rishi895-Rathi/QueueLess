import { useCallback, useEffect, useState } from 'react'
import { Navigate } from 'react-router-dom'
import { api } from '../api'
import { useQueueLive } from '../useQueueLive'

type Queue = { id: string; name: string; status: string }
type Counter = { id: string; name: string; active: boolean }
type Token = { tokenId: string; tokenNumber: number; customerName: string; status: string }

export default function DashboardPage() {
  const [queues, setQueues] = useState<Queue[]>([])
  const [queueId, setQueueId] = useState('')
  const [counters, setCounters] = useState<Counter[]>([])
  const [counterId, setCounterId] = useState('')
  const [tokens, setTokens] = useState<Token[]>([])
  const [error, setError] = useState('')
  const loggedIn = sessionStorage.getItem('jwt') !== null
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
    if (loggedIn) {
      loadQueues()
    }
  }, [loggedIn, loadQueues])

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

  if (!loggedIn) {
    return <Navigate to="/login" replace />
  }

  return (
    <main className="page">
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
        {queueId && <a className="btn-light" href={`/join/${queueId}`} target="_blank">Join page</a>}
      </div>
      {error && <p className="text-red-600">{error}</p>}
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