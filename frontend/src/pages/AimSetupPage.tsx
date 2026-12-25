import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { createAim, generatePlan } from '../api'

export function AimSetupPage() {
  const navigate = useNavigate()
  const [title, setTitle] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function onSubmit(event: FormEvent) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      const created = await createAim(title.trim())
      await generatePlan(created.aimId)
      window.dispatchEvent(new Event('learning-tracker:refresh-nav'))
      navigate(`/aims/${created.aimId}/plan`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not create the goal')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page">
      <h1>Create a goal</h1>
      <p className="lead">Name the topic. The plan is drafted for you, and you can edit it before you start.</p>
      <form className="form goal-create" onSubmit={onSubmit}>
        <label>
          What do you want to learn?
          <input value={title} onChange={(event) => setTitle(event.target.value)} required placeholder="Learn DSA" />
        </label>
        {error && <p className="status error">{error}</p>}
        <button type="submit" disabled={busy}>{busy ? 'Proposing plan…' : 'Propose plan'}</button>
      </form>
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
