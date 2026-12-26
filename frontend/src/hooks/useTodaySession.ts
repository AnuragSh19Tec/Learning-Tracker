import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { fetchToday, finishSession, startSession, stopSession, type TodayStudy } from '../api'
import { studyGatePath } from '../studyGate'

export function useTodaySession() {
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
        const next = studyGatePath(aimId, task, 'session')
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

  return { today, elapsed, error, busy, onStop, onResume, onFinish }
}
