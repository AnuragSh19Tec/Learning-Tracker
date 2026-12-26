import { useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { createAim, generatePlan } from '../api'

export function useCreateGoal() {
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

  return { title, setTitle, error, busy, topic, onSubmit }
}
