import { useCallback, useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { api } from '../api'

type Staff = { id: string; fullName: string; email: string; active: boolean }

export default function StaffPage() {
  const [staff, setStaff] = useState<Staff[]>([])
  const [fullName, setFullName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')

  const load = useCallback(() => {
    api<Staff[]>('/staff')
      .then(setStaff)
      .catch((e: Error) => setError(e.message))
  }, [])

  useEffect(() => {
    load()
  }, [load])

  async function send(path: string, body?: object) {
    setError('')

    try {
      await api(path, { method: 'POST', body: body ? JSON.stringify(body) : undefined })
      load()
      return true
    } catch (e) {
      setError((e as Error).message)
      return false
    }
  }

  async function create(event: FormEvent) {
    event.preventDefault()

    if (await send('/staff', { fullName, email, password })) {
      setFullName('')
      setEmail('')
      setPassword('')
    }
  }

  return (
    <main className="page">
      <form className="card" onSubmit={create}>
        <input className="input" placeholder="Staff ka naam" required value={fullName}
               onChange={(e) => setFullName(e.target.value)} />
        <input className="input" type="email" placeholder="Email" required value={email}
               onChange={(e) => setEmail(e.target.value)} />
        <input className="input" type="password" placeholder="Password (8+)" required minLength={8}
               value={password} onChange={(e) => setPassword(e.target.value)} />
        <button className="btn w-full">Staff add karo</button>
      </form>
      {error && <p className="text-red-600">{error}</p>}
      {staff.map((s) => (
        <div key={s.id} className="card">
          <p>{s.fullName} ({s.email})</p>
          <button className="btn-light"
                  onClick={() => send(`/staff/${s.id}/${s.active ? 'deactivate' : 'activate'}`)}>
            {s.active ? 'Deactivate' : 'Activate'}
          </button>
        </div>
      ))}
    </main>
  )
  }
