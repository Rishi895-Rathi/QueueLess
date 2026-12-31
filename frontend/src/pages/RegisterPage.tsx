import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api'

export default function RegisterPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState({
    businessName: '', category: 'CLINIC', phone: '', fullName: '', email: '', password: '',
  })
  const [error, setError] = useState('')

  function update(key: string, value: string) {
    setForm((current) => ({ ...current, [key]: value }))
  }

  async function register(event: FormEvent) {
    event.preventDefault()

    try {
      await api('/auth/register-business', { method: 'POST', body: JSON.stringify(form) })
      const result = await api<{ accessToken: string }>('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email: form.email, password: form.password }),
      })
      sessionStorage.setItem('jwt', result.accessToken)
      navigate('/dashboard')
    } catch (e) {
      setError((e as Error).message)
    }
  }

  return (
    <main className="page">
      <h1 className="text-2xl font-bold">Business register karo</h1>
      <form className="card" onSubmit={register}>
        <input className="input" placeholder="Business ka naam" required value={form.businessName}
               onChange={(e) => update('businessName', e.target.value)} />
        <select className="input" value={form.category} onChange={(e) => update('category', e.target.value)}>
          {['HOSPITAL', 'CLINIC', 'BANK', 'SERVICE_CENTRE', 'OTHER'].map((c) => <option key={c}>{c}</option>)}
        </select>
        <input className="input" placeholder="Phone (10 digit)" required value={form.phone}
               onChange={(e) => update('phone', e.target.value)} />
        <input className="input" placeholder="Owner ka naam" required value={form.fullName}
               onChange={(e) => update('fullName', e.target.value)} />
        <input className="input" type="email" placeholder="Email" required value={form.email}
               onChange={(e) => update('email', e.target.value)} />
        <input className="input" type="password" placeholder="Password (8+)" required minLength={8}
               value={form.password} onChange={(e) => update('password', e.target.value)} />
        {error && <p className="text-red-600">{error}</p>}
        <button className="btn w-full">Register</button>
      </form>
      <Link className="text-indigo-600" to="/login">Pehle se account hai? Login</Link>
    </main>
  )
}