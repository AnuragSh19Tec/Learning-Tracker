import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { fetchProgressShare, fetchToday, submitNote, type NoteResult, type ProgressShare, type TodayStudy } from '../api'
import { studyGatePath } from '../studyGate'

export function useNotes() {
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
        const next = studyGatePath(aimId, task, 'notes')
        if (next) {
          navigate(next, { replace: true })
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

  return {
    aimId,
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
  }
}
