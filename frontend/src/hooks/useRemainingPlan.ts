import { useEffect, useState, type KeyboardEvent } from 'react'
import { useParams } from 'react-router-dom'
import { fetchAims, fetchPlan, saveRemaining, splitTopic, type Topic } from '../api'
import { moveItem } from '../reorder'

export function useRemainingPlan() {
  const { aimId } = useParams()
  const [topics, setTopics] = useState<Topic[]>([])
  const [editable, setEditable] = useState(true)
  const [splitId, setSplitId] = useState('')
  const [firstTitle, setFirstTitle] = useState('')
  const [secondTitle, setSecondTitle] = useState('')
  const [dragIndex, setDragIndex] = useState<number | null>(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const remaining = topics.filter((topic) => topic.status !== 'ADVANCED')

  useEffect(() => {
    if (!aimId) {
      return
    }
    Promise.all([fetchPlan(aimId), fetchAims()])
      .then(([plan, aims]) => {
        setTopics(plan.topics)
        setEditable(aims.find((aim) => aim.aimId === aimId)?.status !== 'ARCHIVED')
      })
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load the topics still left')
      })
  }, [aimId])

  function focusHandle(topicId: string | undefined) {
    if (!topicId) {
      return
    }
    window.setTimeout(() => {
      document.querySelector<HTMLButtonElement>(`[data-reorder-id="${topicId}"]`)?.focus()
    }, 0)
  }

  async function persistOrder(nextRemaining: Topic[], focusId?: string) {
    if (!aimId) {
      return
    }
    const ids = nextRemaining.map((topic) => topic.id).filter((id): id is string => Boolean(id))
    setBusy(true)
    setError('')
    try {
      const plan = await saveRemaining(aimId, ids)
      setTopics(plan.topics)
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not reorder the topics')
    } finally {
      setBusy(false)
      focusHandle(focusId)
    }
  }

  async function move(index: number, direction: -1 | 1) {
    const nextIndex = index + direction
    if (index === 0 || nextIndex <= 0 || nextIndex >= remaining.length) {
      return
    }
    await persistOrder(moveItem(remaining, index, nextIndex), remaining[index]?.id)
  }

  async function dropOn(index: number) {
    if (dragIndex === null || dragIndex === 0 || index === 0) {
      setDragIndex(null)
      return
    }
    await persistOrder(moveItem(remaining, dragIndex, index))
    setDragIndex(null)
  }

  function onHandleKeyDown(index: number, event: KeyboardEvent<HTMLButtonElement>) {
    if (event.key === 'ArrowUp') {
      event.preventDefault()
      void move(index, -1)
    }
    if (event.key === 'ArrowDown') {
      event.preventDefault()
      void move(index, 1)
    }
  }

  async function onSplit() {
    if (!aimId || !splitId) {
      return
    }
    setBusy(true)
    setError('')
    try {
      const plan = await splitTopic(aimId, splitId, [
        { title: firstTitle, minutes: 10 },
        { title: secondTitle, minutes: 10 },
      ])
      setTopics(plan.topics)
      setSplitId('')
      setFirstTitle('')
      setSecondTitle('')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not split the topic')
    } finally {
      setBusy(false)
    }
  }

  function startSplit(topic: Topic) {
    setSplitId(topic.id ?? '')
    setFirstTitle(`${topic.title} part 1`)
    setSecondTitle(`${topic.title} part 2`)
  }

  return {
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
  }
}
