import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { createAim, generatePlan } from '../api'

function tomorrow() {
  const date = new Date()
  date.setDate(date.getDate() + 14)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

export function AimSetupPage() {
  const navigate = useNavigate()
  const [title, setTitle] = useState('Learn SQL joins')
  const [endDate, setEndDate] = useState(tomorrow())
  const [dailyMinutes, setDailyMinutes] = useState(20)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function onSubmit(event: FormEvent) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      const created = await createAim(title, endDate, dailyMinutes)
      await generatePlan(created.aimId)
      navigate(`/aims/${created.aimId}/plan`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not create the aim')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page">
      <p className="eyebrow">Checkpoint 3 · Aim setup</p>
      <h1>Create an aim</h1>
      <p className="lead">Set one study aim, an end date, and the minutes you can study each day.</p>
      <form className="card form" onSubmit={onSubmit}>
        <label>
          Aim title
          <input value={title} onChange={(event) => setTitle(event.target.value)} required />
        </label>
        <label>
          End date
          <input value={endDate} onChange={(event) => setEndDate(event.target.value)} type="date" required />
        </label>
        <label>
          Minutes per day
          <input
            value={dailyMinutes}
            onChange={(event) => setDailyMinutes(Number(event.target.value))}
            type="number"
            min={10}
            max={120}
            required
          />
        </label>
        {error && <p className="status error">{error}</p>}
        <button type="submit" disabled={busy}>{busy ? 'Creating plan…' : 'Create aim and propose plan'}</button>
      </form>
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
