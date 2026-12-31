import { useState } from 'react'
import type { FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { api } from '../api'
import { getRole } from '../auth'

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
      navigate(getRole() === 'SUPER_ADMIN' ? '/admin' : '/dashboard')
    } catch (e) {
      setError((e as Error).message)
    }
  }

  return (
    <main className="page">
      <h1 className="text-2xl font-bold">Login</h1>
      <form className="card" onSubmit={login}>
        <input className="input" type="email" placeholder="Email" value={email} required
               onChange={(e) => setEmail(e.target.value)} />
        <input className="input" type="password" placeholder="Password" value={password} required
               onChange={(e) => setPassword(e.target.value)} />
        {error && <p className="text-red-600">{error}</p>}
        <button className="btn w-full">Login</button>
      </form>
      <Link className="text-indigo-600" to="/register">Naya business? Register karo</Link>
    </main>
  )
}