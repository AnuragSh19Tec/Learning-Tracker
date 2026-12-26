import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import {
  archiveAim,
  fetchDashboardOverview,
  fetchMe,
  type ActiveAim,
  type Dashboard,
  type MeResponse,
} from '../api'

export type GoalCard = {
  aim: ActiveAim
  dashboard: Dashboard | null
}

export function useDashboard() {
  const navigate = useNavigate()
  const [me, setMe] = useState<MeResponse | null>(null)
  const [goals, setGoals] = useState<GoalCard[]>([])
  const [loaded, setLoaded] = useState(false)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [copiedId, setCopiedId] = useState('')

  async function loadGoals() {
    const [account, cards] = await Promise.all([fetchMe(), fetchDashboardOverview()])
    setMe(account)
    setGoals(cards)
    setLoaded(true)
  }

  useEffect(() => {
    loadGoals().catch(() => {
      navigate('/login')
    })
  }, [navigate])

  async function onArchive(aimId: string) {
    setBusy(true)
    setError('')
    try {
      await archiveAim(aimId)
      await loadGoals()
      window.dispatchEvent(new Event('learning-tracker:refresh-nav'))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not archive the goal')
    } finally {
      setBusy(false)
    }
  }

  return {
    me,
    goals,
    loaded,
    error,
    busy,
    copiedId,
    setCopiedId,
    setError,
    onArchive,
  }
}
