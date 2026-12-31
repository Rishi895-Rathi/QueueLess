import { useCallback, useState } from 'react'
import { useParams } from 'react-router-dom'
import { api } from '../api'
import { useQueueLive } from '../useQueueLive'

type Status = {
  tokenNumber: number
  queueName: string
  status: string
  peopleAhead: number
  estimatedWaitMinutes: number
  counterName: string | null
}

export default function StatusPage() {
  const { tokenId } = useParams()
  const [saved] = useState(() => JSON.parse(localStorage.getItem(`token:${tokenId}`) ?? 'null'))
  const [token, setToken] = useState<Status | null>(null)
  const [error, setError] = useState('')

  const load = useCallback(() => {
    if (!saved) {
      return
    }

    api<Status>(`/public/tokens/${tokenId}`, { headers: { 'X-Token-Key': saved.key } })
      .then(setToken)
      .catch((e: Error) => setError(e.message))
  }, [tokenId, saved])

  useQueueLive(saved?.queueId, load)

  async function cancel() {
    try {
      await api(`/public/tokens/${tokenId}/cancel`, {
        method: 'POST',
        headers: { 'X-Token-Key': saved.key },
      })
      load()
    } catch (e) {
      setError((e as Error).message)
    }
  }

  if (!saved) {
    return <main className="page">Ye token is device par saved nahi hai.</main>
  }

  return (
    <main className="page text-center">
      {error && <p className="text-red-600">{error}</p>}
      {token && (
        <div className="card">
          <p className="text-slate-500">{token.queueName}</p>
          <p className="text-6xl font-bold">{token.tokenNumber}</p>
          <p className="text-xl font-semibold">{token.status}</p>
          {token.status === 'WAITING' && (
            <p>Aage {token.peopleAhead} log, lagbhag {token.estimatedWaitMinutes} minute (andaaza)</p>
          )}
      {token.status === 'WAITING' && token.counterName && <p>Aapka counter: {token.counterName}</p>}
          {token.status === 'CALLED' && <p>Kripya {token.counterName ?? 'counter'} par jaayein</p>}
          {(token.status === 'WAITING' || token.status === 'CALLED') && (
            <button className="btn-light" onClick={cancel}>Token cancel karo</button>
          )}
        </div>
      )}
    </main>
  )
}