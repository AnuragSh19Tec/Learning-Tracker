import { useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { createAim, generatePlan } from '../api'
import { WaitPanel } from '../WaitPanel'

export function AimSetupPage() {
  const navigate = useNavigate()
  const [title, setTitle] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const topic = title.trim()

  async function onSubmit(event: FormEvent) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      const created = await createAim(topic)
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
      {busy ? (
        <WaitPanel
          title={`Drafting a study plan for ${topic}`}
          detail="This can take a little while. The next screen lets you edit the topics before you start."
          prompt={`Meanwhile, write one thing you already know about ${topic}.`}
          steps={[
            'Reading the topic',
            'Choosing a study order',
            'Fitting sessions into the daily minutes',
          ]}
        />
      ) : (
        <form className="form goal-create" onSubmit={onSubmit}>
          <label>
            What do you want to learn?
            <input value={title} onChange={(event) => setTitle(event.target.value)} required placeholder="Learn DSA" />
          </label>
          {error && <p className="status error">{error}</p>}
          <button type="submit" disabled={busy}>Propose plan</button>
        </form>
      )}
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
