import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import {
  fetchQuiz,
  fetchToday,
  retryQuiz,
  submitQuiz,
  type QuizQuestion,
  type QuizResult,
  type TodayStudy,
} from '../api'
import { WaitPanel } from '../WaitPanel'

export function QuizPage() {
  const { aimId } = useParams()
  const navigate = useNavigate()
  const [today, setToday] = useState<TodayStudy | null>(null)
  const [questions, setQuestions] = useState<QuizQuestion[]>([])
  const [selected, setSelected] = useState<Record<string, number>>({})
  const [flagged, setFlagged] = useState<Record<string, boolean>>({})
  const [quizResult, setQuizResult] = useState<QuizResult | null>(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function loadQuiz(id: string, cancelled = () => false) {
    const task = await fetchToday(id)
    if (cancelled()) {
      return
    }
    if (task.status !== 'PENDING') {
      navigate('/dashboard', { replace: true })
      return
    }
    if (task.sessionStatus !== 'FINISHED') {
      navigate(`/aims/${id}/today`, { replace: true })
      return
    }
    if (task.quizPassed) {
      navigate(`/aims/${id}/notes`, { replace: true })
      return
    }
    const quiz = await fetchQuiz(id)
    if (cancelled()) {
      return
    }
    setToday(task)
    setQuestions(quiz.questions)
    setQuizResult(quiz.result)
    setSelected({})
    setFlagged({})
  }

  useEffect(() => {
    if (!aimId) {
      return
    }
    let cancelled = false
    loadQuiz(aimId, () => cancelled).catch((err: unknown) => {
      if (!cancelled) {
        setError(err instanceof Error ? err.message : 'Could not load the quiz')
      }
    })
    return () => {
      cancelled = true
    }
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

  async function onRetry() {
    if (!aimId) {
      return
    }
    setBusy(true)
    setError('')
    try {
      const quiz = await retryQuiz(aimId)
      setQuestions(quiz.questions)
      setQuizResult(null)
      setSelected({})
      setFlagged({})
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not start a new quiz')
    } finally {
      setBusy(false)
    }
  }

  if (!today && !error) {
    return (
      <main className="page">
        <h1>Quiz</h1>
        <WaitPanel
          title="Writing questions for this topic"
          detail="The quiz opens when the questions are ready. A score of 60% or higher opens notes."
          prompt="Meanwhile, name one idea you remember from this study session."
          steps={[
            'Reading the topic you just studied',
            'Writing 3 to 5 questions',
            'Checking that each question has a clear answer',
          ]}
        />
      </main>
    )
  }

  return (
    <main className="page">
      <h1>Quiz</h1>
      {today && (
        <p className="lead">
          Answer 3 to 5 questions on {today.topic}. A score of 60% or higher opens the notes page.
        </p>
      )}

      {!(busy && quizResult && !quizResult.passed) && (
      <section className="card">
        {questions.map((question) => (
          <fieldset className="question" key={question.id} disabled={Boolean(quizResult)}>
            <legend>{question.order}. {question.prompt}</legend>
            {question.options.map((option, index) => (
              <label className="option" key={`${question.id}-${index}`}>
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
          <button className="button-stable" type="button" onClick={onSubmitQuiz} disabled={busy || questions.length === 0}>
            {busy ? 'Scoring…' : 'Submit quiz'}
          </button>
        )}
      </section>
      )}

      {busy && quizResult && !quizResult.passed && (
        <WaitPanel
          title={`Writing a new quiz for ${today?.topic ?? 'this topic'}`}
          detail="A new set of questions is being prepared for this topic."
          prompt="Meanwhile, write the point that felt least clear in the last quiz."
          steps={[
            'Leaving the last attempt behind',
            'Writing a new set of questions',
            'Checking that each question has a clear answer',
          ]}
        />
      )}

      {quizResult && !(busy && !quizResult.passed) && (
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
          {quizResult.passed ? (
            <button type="button" onClick={() => aimId && navigate(`/aims/${aimId}/notes`)}>
              Write notes
            </button>
          ) : (
            <button className="button-stable" type="button" onClick={onRetry} disabled={busy}>
              {busy ? 'Loading new questions…' : 'Requiz'}
            </button>
          )}
        </section>
      )}

      {error && <p className="status error">{error}</p>}
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
