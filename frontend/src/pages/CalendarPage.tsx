import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { fetchCalendar, type StudyDay } from '../api'

export function CalendarPage() {
  const { aimId } = useParams()
  const [days, setDays] = useState<StudyDay[]>([])
  const [error, setError] = useState('')

  useEffect(() => {
    if (!aimId) {
      return
    }
    fetchCalendar(aimId)
      .then((calendar) => setDays(calendar.days))
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load the calendar')
      })
  }, [aimId])

  return (
    <main className="page">
      <p className="eyebrow">Checkpoint 5 · Calendar</p>
      <h1>Outcome calendar</h1>
      <p className="lead">Each past day shows the topic and one outcome. Today’s task stays on the dashboard.</p>
      <section className="card">
        {days.length === 0 && !error && <p>No past days yet.</p>}
        <div className="calendar-grid">
          {days.map((day) => (
            <article className={`calendar-cell ${day.outcome.toLowerCase()}`} key={`${day.date}-${day.topic}`}>
              <p>{day.date}</p>
              <h2>{day.topic}</h2>
              <strong>{day.outcome.toLowerCase()}</strong>
            </article>
          ))}
        </div>
        {error && <p className="status error">{error}</p>}
      </section>
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
