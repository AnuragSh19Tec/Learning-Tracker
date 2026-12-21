import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import {
  fetchProgressShare,
  fetchQuiz,
  fetchToday,
  submitNote,
  submitQuiz,
  type NoteResult,
  type ProgressShare,
  type QuizQuestion,
  type QuizResult,
  type TodayStudy,
} from '../api'
import { copyText } from '../copyText'

export function TodayStudyPage() {
  const { aimId } = useParams()
  const navigate = useNavigate()
  const [today, setToday] = useState<TodayStudy | null>(null)
  const [questions, setQuestions] = useState<QuizQuestion[]>([])
  const [selected, setSelected] = useState<Record<string, number>>({})
  const [flagged, setFlagged] = useState<Record<string, boolean>>({})
  const [quizResult, setQuizResult] = useState<QuizResult | null>(null)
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
      .then(async (task) => {
        setToday(task)
        if (task.status !== 'PENDING') {
          return
        }
        const quiz = await fetchQuiz(aimId)
        setQuestions(quiz.questions)
        setQuizResult(quiz.result)
      })
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load today')
      })
  }, [aimId])

  async function onSubmitQuiz() {
    if (!aimId) {
      return
    }
    setBusy(true)
    setError('')
    try {
      const result = await submitQuiz(
        aimId,
        questions.map((question) => ({
          questionId: question.id,
          selectedIndex: flagged[question.id] ? null : (selected[question.id] ?? null),
          flagged: Boolean(flagged[question.id]),
        })),
      )
      setQuizResult(result)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not submit the quiz')
    } finally {
      setBusy(false)
    }
  }

  async function onSubmitNote() {
    if (!aimId) {
      return
    }
    setBusy(true)
    setError('')
    try {
      setNoteResult(await submitNote(aimId, note))
      setShare(await fetchProgressShare(aimId))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not submit the note')
    } finally {
      setBusy(false)
    }
  }

  if (!today && !error) {
    return (
      <main className="page">
        <p>Loading today’s task…</p>
      </main>
    )
  }

  return (
    <main className="page">
      <p className="eyebrow">Checkpoint 7 · Daily study</p>
      <h1>Today’s task</h1>
      {today && (
        <p className="lead">
          {today.repeatDay ? 'Repeat day: shorter task for the unfinished topic.' : 'Study the topic, take the quiz, then write what you understood.'}
        </p>
      )}

      {today && (
        <section className="card">
          <h2>{today.topic}</h2>
          <dl>
            <div>
              <dt>Task</dt>
              <dd>{today.task}</dd>
            </div>
            <div>
              <dt>Minutes</dt>
              <dd>{today.minutes}</dd>
            </div>
            <div>
              <dt>Status</dt>
              <dd>{today.status}</dd>
            </div>
          </dl>
        </section>
      )}

      {today?.repeatDay && today.missedQuestions?.length > 0 && (
        <section className="card">
          <h2>Questions missed last time</h2>
          <ul className="result-list">
            {today.missedQuestions.map((question) => (
              <li key={question.prompt}>{question.prompt}</li>
            ))}
          </ul>
        </section>
      )}

      {today?.status === 'PENDING' && (
        <section className="card">
          <h2>Quiz</h2>
          {questions.map((question) => (
            <fieldset className="question" key={question.id} disabled={Boolean(quizResult)}>
              <legend>{question.order}. {question.prompt}</legend>
              {question.options.map((option, index) => (
                <label className="option" key={option}>
                  <input
                    type="radio"
                    name={question.id}
                    checked={selected[question.id] === index}
                    onChange={() => setSelected((current) => ({ ...current, [question.id]: index }))}
                    disabled={Boolean(flagged[question.id]) || Boolean(quizResult)}
                  />
                  {option}
                </label>
              ))}
              <label className="flag">
                <input
                  type="checkbox"
                  checked={Boolean(flagged[question.id])}
                  onChange={(event) =>
                    setFlagged((current) => ({ ...current, [question.id]: event.target.checked }))
                  }
                  disabled={Boolean(quizResult)}
                />
                Flag this question
              </label>
            </fieldset>
          ))}
          {!quizResult && (
            <button type="button" onClick={onSubmitQuiz} disabled={busy || questions.length === 0}>
              {busy ? 'Scoring…' : 'Submit quiz'}
            </button>
          )}
        </section>
      )}

      {quizResult && (
        <section className="card">
          <h2>Quiz result</h2>
          <p className={quizResult.passed ? 'status ok' : 'status error'}>
            Score {quizResult.scorePercent}% · {quizResult.passed ? 'Pass' : 'Below 60%'}
          </p>
          <ul className="result-list">
            {quizResult.results.map((result) => (
              <li key={result.questionId}>
                <strong>{result.prompt}</strong>
                <p>
                  {result.flagged
                    ? 'Flagged and left out of the score.'
                    : result.correct
                      ? 'Correct.'
                      : 'Not correct.'}{' '}
                  Answer: {result.correctOption}. {result.reason}
                </p>
              </li>
            ))}
          </ul>
        </section>
      )}

      {quizResult && !noteResult && today?.status === 'PENDING' && (
        <section className="card">
          <h2>Learning note</h2>
          <p className="lead">Write what you understood in your own words. An empty note is rejected. A short or vague note repeats the topic.</p>
          <label className="note-label">
            Note
            <textarea value={note} onChange={(event) => setNote(event.target.value)} rows={6} />
          </label>
          <button type="button" onClick={onSubmitNote} disabled={busy}>
            {busy ? 'Reviewing…' : 'Submit note'}
          </button>
        </section>
      )}

      {noteResult && (
        <section className="card">
          <h2>Next step</h2>
          <p className={noteResult.result === 'CLEAR' ? 'status ok' : 'status error'}>
            Note {noteResult.result} · {noteResult.decision}
          </p>
          <p>{noteResult.sentence}</p>
          {noteResult.nextTask ? (
            <dl>
              <div>
                <dt>Next topic</dt>
                <dd>{noteResult.nextTask.topic}</dd>
              </div>
              <div>
                <dt>Next task</dt>
                <dd>{noteResult.nextTask.task}</dd>
              </div>
            </dl>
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
            <button type="button" onClick={() => navigate('/dashboard')}>Back to dashboard</button>
            {noteResult.nextTask && aimId && (
              <button type="button" className="secondary" onClick={() => window.location.assign(`/aims/${aimId}/today`)}>
                Open the next task
              </button>
            )}
          </div>
        </section>
      )}

      {error && <p className="status error">{error}</p>}
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
