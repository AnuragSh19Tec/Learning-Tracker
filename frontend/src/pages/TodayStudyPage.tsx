import { Link } from 'react-router-dom'
import { formatElapsed, formatStatus } from '../format'
import { useTodaySession } from '../hooks/useTodaySession'

export function TodayStudyPage() {
  const { today, elapsed, error, busy, onStop, onResume, onFinish } = useTodaySession()

  if (!today && !error) {
    return (
      <main className="page">
        <p>Loading the study session…</p>
      </main>
    )
  }

  return (
    <main className="page">
      <h1>Study session</h1>
      {today && (
        <p className="lead">Study this topic, then finish to open the quiz.</p>
      )}

      {today && (
        <section className="session-stage">
          <p className="session-kicker">{formatStatus(today.sessionStatus)}</p>
          <h2>{today.topic}</h2>
          <p className="today-task">{today.task}</p>
          <p className="session-timer" aria-live="polite">{formatElapsed(elapsed)}</p>
          <div className="meta-row">
            <span className="pill">{today.minutes} min planned</span>
            <span className="pill">{formatStatus(today.status)}</span>
          </div>
          <div className="actions session-actions">
            {today.sessionStatus === 'RUNNING' && (
              <button type="button" className="secondary" onClick={onStop} disabled={busy}>
                Stop
              </button>
            )}
            {today.sessionStatus === 'PAUSED' && (
              <button type="button" className="secondary" onClick={onResume} disabled={busy}>
                Resume
              </button>
            )}
            <button className="button-stable" type="button" onClick={onFinish} disabled={busy}>
              {busy ? 'Saving…' : 'Finish'}
            </button>
          </div>
        </section>
      )}

      {error && <p className="status error">{error}</p>}
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
