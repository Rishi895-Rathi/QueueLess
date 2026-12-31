import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { api } from '../api'

type Report = {
  totalTokens: number
  served: number
  cancelled: number
  skipped: number
  averageWaitMinutes: number
  averageServiceMinutes: number
  tokensByHour: Record<string, number>
}

export default function AnalyticsPage() {
  const [days, setDays] = useState('1')
  const [report, setReport] = useState<Report | null>(null)
  const [error, setError] = useState('')

  useEffect(() => {
    api<Report>(`/analytics?days=${days}`)
      .then(setReport)
      .catch((e: Error) => setError(e.message))
  }, [days])

  return (
    <main className="page">
      <Link className="text-indigo-600" to="/dashboard">← Dashboard</Link>
      <select className="input" value={days} onChange={(e) => setDays(e.target.value)}>
        <option value="1">Aaj</option>
        <option value="7">7 din</option>
        <option value="30">30 din</option>
      </select>
      {error && <p className="text-red-600">{error}</p>}
      {report && (
        <>
          <div className="card">
            <p>Total: {report.totalTokens}</p>
            <p>Served: {report.served}</p>
            <p>Cancelled: {report.cancelled}</p>
            <p>Skipped: {report.skipped}</p>
            <p>Average wait: {report.averageWaitMinutes} min</p>
            <p>Average service: {report.averageServiceMinutes} min</p>
          </div>
          <div className="card">
            {Object.entries(report.tokensByHour).map(([hour, count]) => (
              <p key={hour}>{hour}:00 baje: {count} token</p>
            ))}
          </div>
        </>
      )}
    </main>
  )
}