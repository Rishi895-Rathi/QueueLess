import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { api } from '../api'

type QueueInfo = { businessName: string; queueName: string; acceptingCustomers: boolean }
type Joined = { tokenId: string; accessKey: string }

export default function JoinPage() {
  const { queueId } = useParams()
  const navigate = useNavigate()
  const [queue, setQueue] = useState<QueueInfo | null>(null)
  const [name, setName] = useState('')
  const [phone, setPhone] = useState('')
  const [email, setEmail] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    api<QueueInfo>(`/public/queues/${queueId}`)
      .then(setQueue)
      .catch((e: Error) => setError(e.message))
  }, [queueId])

  async function join(event: FormEvent) {
    event.preventDefault()
    setBusy(true)
    setError('')

    try {
      const token = await api<Joined>(`/public/queues/${queueId}/tokens`, {
        method: 'POST',
        body: JSON.stringify({
          customerName: name,
          customerPhone: phone,
          customerEmail: email.trim() || null,
        }),
      })
      localStorage.setItem(`token:${token.tokenId}`, JSON.stringify({ key: token.accessKey, queueId }))
      navigate(`/token/${token.tokenId}`)
    } catch (e) {
      setError((e as Error).message)
      setBusy(false)
    }
  }

  return (
    <main className="page">
      <h1 className="text-2xl font-bold">{queue?.businessName ?? 'QueueLess'}</h1>
      <p className="text-slate-500">{queue?.queueName}</p>
      {error && <p className="text-red-600">{error}</p>}
      {queue && !queue.acceptingCustomers && <p className="card">Queue abhi band hai.</p>}
      {queue?.acceptingCustomers && (
        <form className="card" onSubmit={join}>
          <input className="input" placeholder="Naam" value={name} required
                 onChange={(e) => setName(e.target.value)} />
          <input className="input" placeholder="10 digit phone" value={phone} required pattern="[0-9]{10}"
                 inputMode="numeric" onChange={(e) => setPhone(e.target.value)} />
          <input className="input" type="email" placeholder="Email (optional)" value={email}
                 onChange={(e) => setEmail(e.target.value)} />
          <button className="btn w-full" disabled={busy}>Token lo</button>
        </form>
      )}
    </main>
  )
}