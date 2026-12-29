import { useState } from 'react'
import type { FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../api'

export default function LoginPage() {
  const navigate = useNavigate()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')

  async function login(event: FormEvent) {
    event.preventDefault()

    try {
      const result = await api<{ accessToken: string }>('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password }),
      })
      sessionStorage.setItem('jwt', result.accessToken)
      navigate('/dashboard')
    } catch (e) {
      setError((e as Error).message)
    }
  }

  return (
    <main className="page">
      <h1 className="text-2xl font-bold">Staff login</h1>
      <form className="card" onSubmit={login}>
        <input className="input" type="email" placeholder="Email" value={email} required
               onChange={(e) => setEmail(e.target.value)} />
        <input className="input" type="password" placeholder="Password" value={password} required
               onChange={(e) => setPassword(e.target.value)} />
        {error && <p className="text-red-600">{error}</p>}
        <button className="btn w-full">Login</button>
      </form>
    </main>
  )
}