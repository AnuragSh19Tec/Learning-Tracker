import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import {
  fetchQuiz,
  fetchToday,
  retryQuiz,
  submitQuiz,
  type QuizQuestion,
  type QuizResult,
  type TodayStudy,
} from '../api'
import { studyGatePath } from '../studyGate'

export function useQuiz() {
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
    const next = studyGatePath(id, task, 'quiz')
    if (next) {
      navigate(next, { replace: true })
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

  return {
    aimId,
    today,
    questions,
    selected,
    setSelected,
    flagged,
    setFlagged,
    quizResult,
    error,
    busy,
    onSubmitQuiz,
    onRetry,
  }
}
