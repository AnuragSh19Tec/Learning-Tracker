import { useEffect, useState, type KeyboardEvent } from 'react'
import { Link, useParams } from 'react-router-dom'
import { fetchAims, fetchPlan, saveRemaining, splitTopic, type Topic } from '../api'
import { moveItem } from '../reorder'

export function RemainingTopicsPage() {
  const { aimId } = useParams()
  const [topics, setTopics] = useState<Topic[]>([])
  const [editable, setEditable] = useState(true)
  const [splitId, setSplitId] = useState('')
  const [firstTitle, setFirstTitle] = useState('')
  const [secondTitle, setSecondTitle] = useState('')
  const [dragIndex, setDragIndex] = useState<number | null>(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const remaining = topics.filter((topic) => topic.status !== 'ADVANCED')

  useEffect(() => {
    if (!aimId) {
      return
    }
    Promise.all([fetchPlan(aimId), fetchAims()])
      .then(([plan, aims]) => {
        setTopics(plan.topics)
        setEditable(aims.find((aim) => aim.aimId === aimId)?.status !== 'ARCHIVED')
      })
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load the topics still left')
      })
  }, [aimId])

  function focusHandle(topicId: string | undefined) {
    if (!topicId) {
      return
    }
    window.setTimeout(() => {
      document.querySelector<HTMLButtonElement>(`[data-reorder-id="${topicId}"]`)?.focus()
    }, 0)
  }

  async function persistOrder(nextRemaining: Topic[], focusId?: string) {
    if (!aimId) {
      return
    }
    const ids = nextRemaining.map((topic) => topic.id).filter((id): id is string => Boolean(id))
    setBusy(true)
    setError('')
    try {
      const plan = await saveRemaining(aimId, ids)
      setTopics(plan.topics)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not reorder the topics')
    } finally {
      setBusy(false)
      focusHandle(focusId)
    }
  }

  async function move(index: number, direction: -1 | 1) {
    const nextIndex = index + direction
    if (index === 0 || nextIndex <= 0 || nextIndex >= remaining.length) {
      return
    }
    await persistOrder(moveItem(remaining, index, nextIndex), remaining[index]?.id)
  }

  async function dropOn(index: number) {
    if (dragIndex === null || dragIndex === 0 || index === 0) {
      setDragIndex(null)
      return
    }
    await persistOrder(moveItem(remaining, dragIndex, index))
    setDragIndex(null)
  }

  function onHandleKeyDown(index: number, event: KeyboardEvent<HTMLButtonElement>) {
    if (event.key === 'ArrowUp') {
      event.preventDefault()
      void move(index, -1)
    }
    if (event.key === 'ArrowDown') {
      event.preventDefault()
      void move(index, 1)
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
      <h1>Topics still left</h1>
      <p className="lead">
        {editable
          ? 'Drag to reorder remaining topics, or focus a drag handle and use the arrow keys. The unfinished topic stays first, and past days stay unchanged. You can split a remaining topic.'
          : 'This past goal is read-only. The unfinished topic stayed first, and past days stay unchanged.'}
      </p>
      <section className="plan-board">
        <ol className="topic-list">
          {remaining.map((topic, index) => (
            <li
              key={topic.id ?? topic.order}
              className={dragIndex === index ? 'dragging' : undefined}
              draggable={editable && index > 0 && !busy}
              onDragStart={() => setDragIndex(index)}
              onDragOver={(event) => {
                if (editable && index > 0) {
                  event.preventDefault()
                }
              }}
              onDrop={(event) => {
                event.preventDefault()
                if (editable) {
                  void dropOn(index)
                }
              }}
              onDragEnd={() => setDragIndex(null)}
            >
              {editable && index > 0 && (
                <button
                  type="button"
                  className="drag-handle"
                  data-reorder-id={topic.id}
                  aria-label={`Reorder ${topic.title}`}
                  disabled={busy}
                  onKeyDown={(event) => onHandleKeyDown(index, event)}
                >
                  Drag
                </button>
              )}
              {editable && index === 0 && <span className="drag-handle-spacer" aria-hidden="true">Drag</span>}
              <span className="topic-title">{topic.title}</span>
              <span className="topic-minutes">{topic.minutes} min</span>
              {editable && topic.id && (
                <span className="topic-actions">
                  <button
                    type="button"
                    className="secondary"
                    disabled={busy}
                    onClick={() => {
                      setSplitId(topic.id ?? '')
                      setFirstTitle(`${topic.title} part 1`)
                      setSecondTitle(`${topic.title} part 2`)
                    }}
                  >
                    Split
                  </button>
                </span>
              )}
            </li>
          ))}
        </ol>
        {editable && splitId && (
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
