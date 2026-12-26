import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { fetchProgressShare, fetchToday, submitNote, type NoteResult, type ProgressShare, type TodayStudy } from '../api'
import { copyText } from '../copyText'
import { formatStatus } from '../format'
import { WaitPanel } from '../WaitPanel'

export function NotesPage() {
  const { aimId } = useParams()
  const navigate = useNavigate()
  const [today, setToday] = useState<TodayStudy | null>(null)
  const [note, setNote] = useState('')
  const [noteResult, setNoteResult] = useState<NoteResult | null>(null)
  const [share, setShare] = useState<ProgressShare | null>(null)
  const [copied, setCopied] = useState(false)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    if (!aimId) {
      return
    }
    fetchToday(aimId)
      .then((task) => {
        if (task.status !== 'PENDING') {
          navigate('/dashboard', { replace: true })
          return
        }
        if (task.sessionStatus !== 'FINISHED') {
          navigate(`/aims/${aimId}/today`, { replace: true })
          return
        }
        if (!task.quizPassed) {
          navigate(`/aims/${aimId}/quiz`, { replace: true })
          return
        }
        setToday(task)
      })
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load notes')
      })
  }, [aimId, navigate])

  async function onSubmitNote() {
    if (!aimId) {
      return
    }
    if (!note.trim()) {
      setError('Notes are required for this topic.')
      return
    }
    setBusy(true)
    setError('')
    try {
      const saved = await submitNote(aimId, note)
      setNoteResult(saved)
      setShare(await fetchProgressShare(aimId))
      window.dispatchEvent(new Event('learning-tracker:refresh-nav'))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not save the notes')
    } finally {
      setBusy(false)
    }
  }

  function goNext() {
    if (!aimId) {
      return
    }
    if (noteResult?.nextTask) {
      navigate(`/aims/${aimId}/today`)
      return
    }
    navigate('/dashboard')
  }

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
                <a className="button-link" href={share.whatsappUrl} target="_blank" rel="noreferrer">
                  Open WhatsApp
                </a>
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
