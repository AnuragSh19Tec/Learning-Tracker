import { Link } from 'react-router-dom'
import { copyText } from '../copyText'
import { formatStatus } from '../format'
import { WaitPanel } from '../WaitPanel'
import { useNotes } from '../hooks/useNotes'

export function NotesPage() {
  const {
    today,
    note,
    setNote,
    noteResult,
    share,
    copied,
    setCopied,
    error,
    setError,
    busy,
    onSubmitNote,
    goNext,
  } = useNotes()

  if (!today && !error) {
    return (
      <main className="page">
        <p>Loading notes…</p>
      </main>
    )
  }

  return (
    <main className="page">
      <h1>Notes</h1>
      {today && (
        <p className="lead">Write notes for {today.topic}. Notes are required before the next topic.</p>
      )}

      {today && !noteResult && busy && (
        <>
          <section className="card">
            <label className="note-label">
              Notes
              <textarea value={note} readOnly rows={8} />
            </label>
          </section>
          <WaitPanel
            title={`Reading your notes for ${today.topic}`}
            detail="The next topic opens after the notes are saved. Vague notes still let you continue."
            prompt="Meanwhile, jot one detail you want to remember. This scratch note is not saved."
            steps={[
              'Checking that the notes are complete',
              'Reading what you wrote',
              'Preparing the next topic',
            ]}
          />
        </>
      )}

      {today && !noteResult && !busy && (
        <section className="card">
          <label className="note-label">
            Notes
            <textarea value={note} onChange={(event) => setNote(event.target.value)} rows={8} required />
          </label>
          <button className="button-stable" type="button" onClick={onSubmitNote} disabled={busy}>
            Save notes
          </button>
        </section>
      )}

      {noteResult && (
        <section className="card">
          <h2>Next topic</h2>
          <p className="status ok">
            Notes saved · {formatStatus(noteResult.result)}
          </p>
          <p>{noteResult.sentence}</p>
          {noteResult.nextTask ? (
            <p className="today-task">{noteResult.nextTask.topic}</p>
          ) : (
            <p>The plan has no remaining topic.</p>
          )}
          {share && (
            <div className="share-block">
              <h2>Daily progress line</h2>
              <input className="progress-line-input" readOnly value={share.progressLine} />
              <div className="actions">
                <button
                  type="button"
                  onClick={async () => {
                    const ok = await copyText(share.progressLine)
                    setCopied(ok)
                    if (!ok) {
                      setError('Could not copy the line')
                    }
                  }}
                >
                  Copy the line
                </button>
              </div>
              {copied && <p className="status ok">Copied.</p>}
            </div>
          )}
          <div className="actions">
            <button type="button" onClick={goNext}>
              {noteResult.nextTask ? 'Start the next topic' : 'Back to dashboard'}
            </button>
          </div>
        </section>
      )}

      {error && <p className="status error">{error}</p>}
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
