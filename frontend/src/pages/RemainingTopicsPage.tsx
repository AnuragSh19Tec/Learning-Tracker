import { Link } from 'react-router-dom'
import { useRemainingPlan } from '../hooks/useRemainingPlan'

export function RemainingTopicsPage() {
  const {
    remaining,
    editable,
    splitId,
    firstTitle,
    setFirstTitle,
    secondTitle,
    setSecondTitle,
    dragIndex,
    setDragIndex,
    error,
    busy,
    dropOn,
    onHandleKeyDown,
    onSplit,
    startSplit,
  } = useRemainingPlan()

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
                    onClick={() => startSplit(topic)}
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
