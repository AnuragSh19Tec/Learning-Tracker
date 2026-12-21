import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { fetchPlan, saveRemaining, splitTopic, type Topic } from '../api'

export function RemainingTopicsPage() {
  const { aimId } = useParams()
  const [topics, setTopics] = useState<Topic[]>([])
  const [splitId, setSplitId] = useState('')
  const [firstTitle, setFirstTitle] = useState('')
  const [secondTitle, setSecondTitle] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const remaining = topics.filter((topic) => topic.status !== 'ADVANCED')

  useEffect(() => {
    if (!aimId) {
      return
    }
    fetchPlan(aimId)
      .then((plan) => setTopics(plan.topics))
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load the topics still left')
      })
  }, [aimId])

  async function move(index: number, direction: -1 | 1) {
    if (!aimId) {
      return
    }
    const nextIndex = index + direction
    if (index === 0 || nextIndex <= 0 || nextIndex >= remaining.length) {
      return
    }
    const ids = remaining.map((topic) => topic.id).filter((id): id is string => Boolean(id))
    const swap = ids[index]
    ids[index] = ids[nextIndex]
    ids[nextIndex] = swap
    setBusy(true)
    setError('')
    try {
      const plan = await saveRemaining(aimId, ids)
      setTopics(plan.topics)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not reorder the topics')
    } finally {
      setBusy(false)
    }
  }

  async function onSplit() {
    if (!aimId || !splitId) {
      return
    }
    setBusy(true)
    setError('')
    try {
      const plan = await splitTopic(aimId, splitId, [
        { title: firstTitle, minutes: 10 },
        { title: secondTitle, minutes: 10 },
      ])
      setTopics(plan.topics)
      setSplitId('')
      setFirstTitle('')
      setSecondTitle('')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not split the topic')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page">
      <p className="eyebrow">Checkpoint 5 · Topics still left</p>
      <h1>Topics still left</h1>
      <p className="lead">Reorder or split only the remaining topics. The unfinished topic stays next, and past days stay unchanged.</p>
      <section className="card">
        <ol className="topic-list">
          {remaining.map((topic, index) => (
            <li key={topic.id ?? topic.order}>
              <span>{topic.title}</span>
              <span>{topic.minutes} min</span>
              {index > 0 && (
                <>
                  <button type="button" className="secondary" disabled={busy} onClick={() => move(index, -1)}>Up</button>
                  <button type="button" className="secondary" disabled={busy || index === remaining.length - 1} onClick={() => move(index, 1)}>Down</button>
                </>
              )}
              {topic.id && (
                <button
                  type="button"
                  disabled={busy}
                  onClick={() => {
                    setSplitId(topic.id ?? '')
                    setFirstTitle(`${topic.title} part 1`)
                    setSecondTitle(`${topic.title} part 2`)
                  }}
                >
                  Split
                </button>
              )}
            </li>
          ))}
        </ol>
        {splitId && (
          <form
            className="form"
            onSubmit={(event) => {
              event.preventDefault()
              void onSplit()
            }}
          >
            <label>
              First topic
              <input value={firstTitle} onChange={(event) => setFirstTitle(event.target.value)} required />
            </label>
            <label>
              Second topic
              <input value={secondTitle} onChange={(event) => setSecondTitle(event.target.value)} required />
            </label>
            <button type="submit" disabled={busy}>Save split</button>
          </form>
        )}
        {error && <p className="status error">{error}</p>}
      </section>
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
