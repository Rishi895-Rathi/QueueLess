import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { api } from '../api'
import QrCard from '../QrCard'
import CounterCard from '../CounterCard'

type Queue = { id: string; name: string; status: string }

export default function QueuesPage() {
  const [queues, setQueues] = useState<Queue[]>([])
  const [name, setName] = useState('')
  const [minutes, setMinutes] = useState('10')
  const [error, setError] = useState('')

  const load = useCallback(() => {
    api<Queue[]>('/queues')
      .then(setQueues)
      .catch((e: Error) => setError(e.message))
  }, [])

  useEffect(() => {
    load()
  }, [load])

  async function create(event: FormEvent) {
    event.preventDefault()
    setError('')

    try {
      await api('/queues', { method: 'POST', body: JSON.stringify({ name, averageServiceMinutes: Number(minutes) }) })
      setName('')
      load()
    } catch (e) {
      setError((e as Error).message)
    }
  }

  return (
    <main className="page">
      <form className="card" onSubmit={create}>
        <input className="input" placeholder="Nayi queue, jaise General OPD" required value={name}
               onChange={(e) => setName(e.target.value)} />
        <label className="block text-sm text-slate-600">
          Ek customer mein kitne minute lagte hain?
          <input className="input" type="number" min={1} max={240} required value={minutes}
                 onChange={(e) => setMinutes(e.target.value)} />
        </label>
        <button className="btn w-full">Queue banao</button>
      </form>
      {error && <p className="text-red-600">{error}</p>}
      {queues.map((q) => (
        <section key={q.id} className="space-y-2">
          <h2 className="font-bold">{q.name} ({q.status})</h2>
          <QrCard queueId={q.id} />
          <CounterCard queueId={q.id} />
          <a className="text-indigo-600" href={`/join/${q.id}`} target="_blank">Join page preview</a>
        </section>
      ))}
    </main>
  )
}