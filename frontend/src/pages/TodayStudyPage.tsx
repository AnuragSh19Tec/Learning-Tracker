import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { fetchToday, finishSession, startSession, stopSession, type TodayStudy } from '../api'
import { formatElapsed, formatStatus } from '../format'

function continuePath(aimId: string, today: TodayStudy) {
  if (today.status !== 'PENDING') {
    return '/dashboard'
  }
  if (today.sessionStatus === 'FINISHED' && today.quizPassed) {
    return `/aims/${aimId}/notes`
  }
  if (today.sessionStatus === 'FINISHED') {
    return `/aims/${aimId}/quiz`
  }
  return null
}

export function TodayStudyPage() {
  const { aimId } = useParams()
  const navigate = useNavigate()
  const [today, setToday] = useState<TodayStudy | null>(null)
  const [elapsed, setElapsed] = useState(0)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    if (!aimId) {
      return
    }
    fetchToday(aimId)
      .then(async (task) => {
        const next = continuePath(aimId, task)
        if (next) {
          navigate(next, { replace: true })
          return
        }
        const started = task.sessionStatus === 'IDLE' || task.sessionStatus === 'PAUSED'
          ? await startSession(aimId)
          : task
        setToday(started)
        setElapsed(started.elapsedSeconds)
      })
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load today')
      })
  }, [aimId, navigate])

  useEffect(() => {
    if (today?.sessionStatus !== 'RUNNING') {
      return
    }
    const timer = window.setInterval(() => {
      setElapsed((current) => current + 1)
    }, 1000)
    return () => window.clearInterval(timer)
  }, [today?.sessionStatus])

  async function onStop() {
    if (!aimId) {
      return
    }
    setBusy(true)
    setError('')
    try {
      const paused = await stopSession(aimId)
      setToday(paused)
      setElapsed(paused.elapsedSeconds)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not stop the timer')
    } finally {
      setBusy(false)
    }
  }

  async function onResume() {
    if (!aimId) {
      return
    }
    setBusy(true)
    setError('')
    try {
      const running = await startSession(aimId)
      setToday(running)
      setElapsed(running.elapsedSeconds)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not resume the timer')
    } finally {
      setBusy(false)
    }
  }

  async function onFinish() {
    if (!aimId) {
      return
    }
    setBusy(true)
    setError('')
    try {
      await finishSession(aimId)
      navigate(`/aims/${aimId}/quiz`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not finish the session')
    } finally {
      setBusy(false)
    }
  }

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
