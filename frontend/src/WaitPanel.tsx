import { useEffect, useState } from 'react'

type WaitPanelProps = {
  title: string
  detail: string
  prompt: string
  steps: string[]
}

export function WaitPanel({ title, detail, prompt, steps }: WaitPanelProps) {
  const [step, setStep] = useState(0)
  const [note, setNote] = useState('')

  useEffect(() => {
    if (steps.length < 2) {
      return
    }
    const timer = window.setInterval(() => {
      setStep((current) => (current + 1) % steps.length)
    }, 2400)
    return () => window.clearInterval(timer)
  }, [steps.length])

  return (
    <section className="wait-panel" aria-live="polite" aria-busy="true">
      <div className="wait-panel-mark" aria-hidden="true">
        <span />
        <span />
        <span />
      </div>
      <h2>{title}</h2>
      <p className="wait-panel-detail">{detail}</p>
      <p className="wait-panel-step">{steps[step] ?? steps[0]}</p>
      <label className="note-label">
        {prompt}
        <textarea
          value={note}
          onChange={(event) => setNote(event.target.value)}
          rows={4}
          placeholder="Optional. Not saved."
        />
      </label>
    </section>
  )
}
