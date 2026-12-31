import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'

type Business = {
  name: string
  phone: string
  openingTime: string | null
  closingTime: string | null
  weeklyOff: string | null
}

const DAYS = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY']

export default function SettingsPage() {
  const [form, setForm] = useState({ name: '', phone: '', openingTime: '', closingTime: '', weeklyOff: '' })
  const [message, setMessage] = useState('')

  useEffect(() => {
    api<Business>('/business/me')
      .then((b) => setForm({
        name: b.name,
        phone: b.phone,
        openingTime: b.openingTime?.slice(0, 5) ?? '',
        closingTime: b.closingTime?.slice(0, 5) ?? '',
        weeklyOff: b.weeklyOff ?? '',
      }))
      .catch((e: Error) => setMessage(e.message))
  }, [])

  function update(key: string, value: string) {
    setForm((current) => ({ ...current, [key]: value }))
  }

  async function save(event: FormEvent) {
    event.preventDefault()

    try {
      await api('/business/me', {
        method: 'PUT',
        body: JSON.stringify({
          name: form.name,
          phone: form.phone,
          openingTime: form.openingTime || null,
          closingTime: form.closingTime || null,
          weeklyOff: form.weeklyOff || null,
        }),
      })
      setMessage('Save ho gaya')
    } catch (e) {
      setMessage((e as Error).message)
    }
  }

  return (
    <main className="page">
      <Link className="text-indigo-600" to="/dashboard">← Dashboard</Link>
      <form className="card" onSubmit={save}>
        <input className="input" aria-label="Business name" required value={form.name}
               onChange={(e) => update('name', e.target.value)} />
        <input className="input" aria-label="Phone" required value={form.phone}
               onChange={(e) => update('phone', e.target.value)} />
        <label className="block">Opening time
          <input className="input" type="time" value={form.openingTime}
                 onChange={(e) => update('openingTime', e.target.value)} />
        </label>
        <label className="block">Closing time
          <input className="input" type="time" value={form.closingTime}
                 onChange={(e) => update('closingTime', e.target.value)} />
        </label>
        <select className="input" value={form.weeklyOff} onChange={(e) => update('weeklyOff', e.target.value)}>
          <option value="">Koi weekly off nahi</option>
          {DAYS.map((day) => <option key={day}>{day}</option>)}
        </select>
        <button className="btn w-full">Save</button>
        {message && <p>{message}</p>}
      </form>
    </main>
  )
}