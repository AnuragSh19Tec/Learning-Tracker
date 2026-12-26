import { Link } from 'react-router-dom'
import { formatDate, formatStatus } from '../format'
import { useCalendar } from '../hooks/useCalendar'

export function CalendarPage() {
  const { days, error } = useCalendar()

  return (
    <main className="page">
      <h1>Outcome calendar</h1>
      <p className="lead">Each past day shows the topic and one outcome. Today’s task stays on the dashboard.</p>
      <section className="card">
        <div className="calendar-legend" aria-label="Outcome colours">
          <span className="pill advanced">Advanced</span>
          <span className="pill repeated">Repeated</span>
          <span className="pill missed">Missed</span>
        </div>
        {days.length === 0 && !error && <p>No past days yet.</p>}
        <div className="calendar-grid">
          {days.map((day) => (
            <article className={`calendar-cell ${day.outcome.toLowerCase()}`} key={`${day.date}-${day.topic}`}>
              <p>{formatDate(day.date)}</p>
              <h2>{day.topic}</h2>
              <strong className={`outcome ${day.outcome.toLowerCase()}`}>{formatStatus(day.outcome)}</strong>
            </article>
          ))}
        </div>
        {error && <p className="status error">{error}</p>}
      </section>
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
