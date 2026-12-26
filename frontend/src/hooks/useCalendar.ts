import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { fetchCalendar, type StudyDay } from '../api'

export function useCalendar() {
  const { aimId } = useParams()
  const [days, setDays] = useState<StudyDay[]>([])
  const [error, setError] = useState('')

  useEffect(() => {
    if (!aimId) {
      return
    }
    fetchCalendar(aimId)
      .then((calendar) => setDays(calendar.days))
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load the calendar')
      })
  }, [aimId])

  return { days, error }
}
