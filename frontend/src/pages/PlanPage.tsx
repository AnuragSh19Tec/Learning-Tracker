import { useEffect, useState, type KeyboardEvent } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { confirmPlan, fetchAims, fetchPlan, rememberAim, savePlan, type Topic } from '../api'
import { moveItem } from '../reorder'

function resequence(topics: Topic[]) {
  return topics.map((topic, index) => ({ ...topic, order: index + 1 }))
}

function withRowId(topic: Topic): Topic {
  return topic.id ? topic : { ...topic, id: crypto.randomUUID() }
}

export function PlanPage() {
  const { aimId } = useParams()
  const navigate = useNavigate()
  const [topics, setTopics] = useState<Topic[]>([])
  const [overflow, setOverflow] = useState<string[]>([])
  const [status, setStatus] = useState('')
  const [aimStatus, setAimStatus] = useState('ACTIVE')
  const [dailyMinutes, setDailyMinutes] = useState(20)
  const [dragIndex, setDragIndex] = useState<number | null>(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    if (!aimId) {
      return
    }
    rememberAim(aimId)
    Promise.all([fetchPlan(aimId), fetchAims()])
      .then(([plan, aims]) => {
        const aim = aims.find((item) => item.aimId === aimId)
        setTopics(plan.topics.map(withRowId))
        setOverflow(plan.overflow ?? [])
        setStatus(plan.status)
        setAimStatus(aim?.status ?? 'ACTIVE')
        setDailyMinutes(aim?.dailyMinutes ?? plan.topics[0]?.minutes ?? 20)
      })
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load the plan')
      })
  }, [aimId])

  const editable = status !== 'CONFIRMED' && aimStatus !== 'ARCHIVED'

  function updateTopic(order: number, patch: Partial<Topic>) {
    setTopics((current) => current.map((topic) => (topic.order === order ? { ...topic, ...patch } : topic)))
  }

  function move(index: number, direction: -1 | 1) {
    setTopics((current) => resequence(moveItem(current, index, index + direction)))
  }

  function dropOn(index: number) {
    if (dragIndex === null) {
      return
    }
    setTopics((current) => resequence(moveItem(current, dragIndex, index)))
    setDragIndex(null)
  }

  function onHandleKeyDown(index: number, event: KeyboardEvent<HTMLButtonElement>) {
    if (event.key === 'ArrowUp') {
      event.preventDefault()
      move(index, -1)
    }
    if (event.key === 'ArrowDown') {
      event.preventDefault()
      move(index, 1)
    }
  }

  function addTopic(title = '') {
    setTopics((current) => resequence([...current, withRowId({ order: current.length + 1, title, minutes: dailyMinutes })]))
  }

  function addOverflow(title: string) {
    addTopic(title)
    setOverflow((current) => current.filter((item) => item !== title))
  }

  function removeTopic(order: number) {
    setTopics((current) => resequence(current.filter((topic) => topic.order !== order)))
  }

  async function onConfirm() {
    if (!aimId) {
      return
    }
    setBusy(true)
    setError('')
    try {
      const edited = resequence(topics.filter((topic) => topic.title.trim()))
      await savePlan(aimId, edited)
      await confirmPlan(aimId, edited)
      window.dispatchEvent(new Event('learning-tracker:refresh-nav'))
      navigate(`/aims/${aimId}/today`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not confirm the plan')
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="page">
      <h1>Review the plan</h1>
      <p className="lead">
        {editable
          ? 'Edit topics, drag to reorder or use the drag handle with the arrow keys, then confirm and start. The first topic becomes the first study session.'
          : aimStatus === 'ARCHIVED'
            ? 'This past goal is read-only. The plan stays visible, and study stays closed.'
            : 'This plan is confirmed. After start, only topics still left can be reordered or split.'}
      </p>
      <section className="plan-board">
        {topics.length === 0 && !error && <p>Loading the plan…</p>}
        <ol className="topic-list">
          {topics.map((topic, index) => (
            <li
              key={topic.id ?? topic.order}
              className={dragIndex === index ? 'dragging' : undefined}
              draggable={editable}
              onDragStart={() => setDragIndex(index)}
              onDragOver={(event) => {
                if (editable) {
                  event.preventDefault()
                }
              }}
              onDrop={(event) => {
                event.preventDefault()
                if (editable) {
                  dropOn(index)
                }
              }}
              onDragEnd={() => setDragIndex(null)}
            >
              {editable && (
                <button
                  type="button"
                  className="drag-handle"
                  data-reorder-id={topic.id}
                  aria-label={`Reorder ${topic.title || `topic ${topic.order}`}`}
                  onKeyDown={(event) => onHandleKeyDown(index, event)}
                >
                  Drag
                </button>
              )}
              <input
                value={topic.title}
                onChange={(event) => updateTopic(topic.order, { title: event.target.value })}
                disabled={!editable}
                draggable={false}
              />
              <input
                className="minutes-input"
                type="number"
                min={10}
                max={dailyMinutes}
                value={topic.minutes}
                onChange={(event) => updateTopic(topic.order, { minutes: Number(event.target.value) })}
                disabled={!editable}
                aria-label={`Minutes for topic ${topic.order}`}
              />
              <span>min</span>
              {editable && (
                <span className="topic-actions">
                  <button type="button" className="secondary" onClick={() => removeTopic(topic.order)} disabled={topics.length < 2}>
                    Remove
                  </button>
                </span>
              )}
            </li>
          ))}
        </ol>
        {editable && (
          <div className="actions">
            <button type="button" className="secondary" onClick={() => addTopic()}>
              Add topic
            </button>
          </div>
        )}
        {editable && overflow.length > 0 && (
          <div className="overflow-list">
            <h2>Topics that did not fit the date window</h2>
            <ul>
              {overflow.map((title) => (
                <li key={title}>
                  <span>{title}</span>
                  <button type="button" className="secondary" onClick={() => addOverflow(title)}>
                    Add to plan
                  </button>
                </li>
              ))}
            </ul>
          </div>
        )}
        {error && <p className="status error">{error}</p>}
        {editable && (
          <button className="button-stable" type="button" onClick={onConfirm} disabled={busy || topics.length === 0}>
            {busy ? 'Starting…' : 'Confirm and start'}
          </button>
        )}
        {!editable && status === 'CONFIRMED' && aimStatus !== 'ARCHIVED' && aimId && (
          <Link className="button-link" to={`/aims/${aimId}/today`}>
            Continue studying
          </Link>
        )}
      </section>
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
