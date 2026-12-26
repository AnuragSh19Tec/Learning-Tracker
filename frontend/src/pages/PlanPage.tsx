import { Link } from 'react-router-dom'
import { useAimPlan } from '../hooks/useAimPlan'

export function PlanPage() {
  const {
    aimId,
    topics,
    overflow,
    status,
    aimStatus,
    dailyMinutes,
    dragIndex,
    setDragIndex,
    error,
    busy,
    editable,
    updateTopic,
    dropOn,
    onHandleKeyDown,
    addTopic,
    addOverflow,
    removeTopic,
    onConfirm,
  } = useAimPlan()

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
