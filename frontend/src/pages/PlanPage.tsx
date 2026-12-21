import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { confirmPlan, fetchPlan, type Topic } from '../api'

export function PlanPage() {
  const { aimId } = useParams()
  const navigate = useNavigate()
  const [topics, setTopics] = useState<Topic[]>([])
  const [status, setStatus] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    if (!aimId) {
      return
    }
    fetchPlan(aimId)
      .then((plan) => {
        setTopics(plan.topics)
        setStatus(plan.status)
      })
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load the plan')
      })
  }, [aimId])

  function updateTitle(order: number, title: string) {
    setTopics((current) => current.map((topic) => (topic.order === order ? { ...topic, title } : topic)))
  }

  async function onConfirm() {
    if (!aimId) {
      return
    }
    setBusy(true)
    setError('')
    try {
      await confirmPlan(aimId, topics)
      navigate('/dashboard')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not confirm the plan')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page">
      <p className="eyebrow">Checkpoint 7 · Study plan</p>
      <h1>Review the plan</h1>
      <p className="lead">Edit the topic names before you confirm. The first topic becomes the first daily task.</p>
      <section className="card">
        {topics.length === 0 && !error && <p>Loading the plan…</p>}
        <ol className="topic-list">
          {topics.map((topic) => (
            <li key={topic.order}>
              <input
                value={topic.title}
                onChange={(event) => updateTitle(topic.order, event.target.value)}
                disabled={status === 'CONFIRMED'}
              />
              <span>{topic.minutes} min</span>
            </li>
          ))}
        </ol>
        {error && <p className="status error">{error}</p>}
        {status !== 'CONFIRMED' && (
          <button type="button" onClick={onConfirm} disabled={busy || topics.length === 0}>
            {busy ? 'Confirming…' : 'Confirm plan'}
          </button>
        )}
      </section>
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
