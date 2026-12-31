import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { api } from './api'

type Counter = { id: string; name: string; active: boolean; paused: boolean }

export default function CounterCard({ queueId }: { queueId: string }) {
  const [counters, setCounters] = useState<Counter[]>([])
  const [name, setName] = useState('')
  const [error, setError] = useState('')

  const load = useCallback(() => {
    api<Counter[]>(`/queues/${queueId}/counters`)
      .then(setCounters)
      .catch((e: Error) => setError(e.message))
  }, [queueId])

  useEffect(() => {
    load()
  }, [load])

  async function send(path: string, body?: object) {
    setError('')

    try {
      await api(`/queues/${queueId}/counters${path}`, {
        method: 'POST',
        body: body ? JSON.stringify(body) : undefined,
      })
      load()
      return true
    } catch (e) {
      setError((e as Error).message)
      return false
    }
  }

  async function add(event: FormEvent) {
    event.preventDefault()

    if (await send('', { name })) {
      setName('')
    }
  }

  return (
    <div className="card">
      {counters.map((c) => (
        <div key={c.id} className="flex items-center justify-between gap-2">
          <span>{c.name} {!c.active && '(band)'} {c.paused && '(paused)'}</span>
          <div className="flex gap-2">
            <button className="btn-light" onClick={() => send(`/${c.id}/${c.paused ? 'resume' : 'pause'}`)}>
              {c.paused ? 'Resume' : 'Pause'}
            </button>
            <button className="btn-light"
                    onClick={() => send(`/${c.id}/${c.active ? 'deactivate' : 'activate'}`)}>
              {c.active ? 'Band karo' : 'Chalu karo'}
            </button>
          </div>
        </div>
      ))}
      <form className="flex gap-2" onSubmit={add}>
        <input className="input" placeholder="Counter 2 ya Dr. Sharma" required maxLength={50}
               value={name} onChange={(e) => setName(e.target.value)} />
        <button className="btn">Add</button>
      </form>
      {error && <p className="text-red-600">{error}</p>}
    </div>
  )
}