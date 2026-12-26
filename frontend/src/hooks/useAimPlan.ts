import { useEffect, useState, type KeyboardEvent } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { confirmPlan, fetchAims, fetchPlan, rememberAim, savePlan, type Topic } from '../api'
import { moveItem } from '../reorder'

function resequence(topics: Topic[]) {
  return topics.map((topic, index) => ({ ...topic, order: index + 1 }))
}

function withRowId(topic: Topic): Topic {
  return topic.id ? topic : { ...topic, id: crypto.randomUUID() }
}

export function useAimPlan() {
  const { aimId } = useParams()
  const navigate = useNavigate()
  const [topics, setTopics] = useState<Topic[]>([])
  const [overflow, setOverflow] = useState<string[]>([])
  const [status, setStatus] = useState('')
  const [aimStatus, setAimStatus] = useState('ACTIVE')
  const [dailyMinutes, setDailyMinutes] = useState(20)
  const [dragIndex, setDragIndex] = useState<number | null>(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    if (!aimId) {
      return
    }
    rememberAim(aimId)
    Promise.all([fetchPlan(aimId), fetchAims()])
      .then(([plan, aims]) => {
        const aim = aims.find((item) => item.aimId === aimId)
        setTopics(plan.topics.map(withRowId))
        setOverflow(plan.overflow ?? [])
        setStatus(plan.status)
        setAimStatus(aim?.status ?? 'ACTIVE')
        setDailyMinutes(aim?.dailyMinutes ?? plan.topics[0]?.minutes ?? 20)
      })
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load the plan')
      })
  }, [aimId])

  const editable = status !== 'CONFIRMED' && aimStatus !== 'ARCHIVED'

  function updateTopic(order: number, patch: Partial<Topic>) {
    setTopics((current) => current.map((topic) => (topic.order === order ? { ...topic, ...patch } : topic)))
  }

  function move(index: number, direction: -1 | 1) {
    setTopics((current) => resequence(moveItem(current, index, index + direction)))
  }

  function dropOn(index: number) {
    if (dragIndex === null) {
      return
    }
    setTopics((current) => resequence(moveItem(current, dragIndex, index)))
    setDragIndex(null)
  }

  function onHandleKeyDown(index: number, event: KeyboardEvent<HTMLButtonElement>) {
    if (event.key === 'ArrowUp') {
      event.preventDefault()
      move(index, -1)
    }
    if (event.key === 'ArrowDown') {
      event.preventDefault()
      move(index, 1)
    }
  }

  function addTopic(title = '') {
    setTopics((current) => resequence([...current, withRowId({ order: current.length + 1, title, minutes: dailyMinutes })]))
  }

  function addOverflow(title: string) {
    addTopic(title)
    setOverflow((current) => current.filter((item) => item !== title))
  }

  function removeTopic(order: number) {
    setTopics((current) => resequence(current.filter((topic) => topic.order !== order)))
  }

  async function onConfirm() {
    if (!aimId) {
      return
    }
    setBusy(true)
    setError('')
    try {
      const edited = resequence(topics.filter((topic) => topic.title.trim()))
      await savePlan(aimId, edited)
      await confirmPlan(aimId, edited)
      window.dispatchEvent(new Event('learning-tracker:refresh-nav'))
      navigate(`/aims/${aimId}/today`)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not confirm the plan')
    } finally {
      setBusy(false)
    }
  }

  return {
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
  }
}
