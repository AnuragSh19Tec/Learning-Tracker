const STATUS_LABELS: Record<string, string> = {
  ACTIVE: 'Active',
  ARCHIVED: 'Past',
  CONFIRMED: 'Confirmed',
  PENDING: 'Ready to study',
  ADVANCED: 'Advanced',
  REPEATED: 'Repeated',
  MISSED: 'Missed',
  DRAFT: 'Draft',
  CLEAR: 'Clear',
  VAGUE: 'Vague',
  ADVANCE: 'Advance',
  REPEAT: 'Repeat',
  IDLE: 'Not started',
  RUNNING: 'Studying',
  PAUSED: 'Paused',
  FINISHED: 'Finished',
}

export function formatDate(isoDate: string) {
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(isoDate)
  if (!match) {
    return isoDate
  }
  const date = new Date(Date.UTC(Number(match[1]), Number(match[2]) - 1, Number(match[3])))
  return new Intl.DateTimeFormat('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
    timeZone: 'UTC',
  }).format(date)
}

export function formatStatus(value: string | null | undefined) {
  if (!value) {
    return ''
  }
  return STATUS_LABELS[value] ?? value
}

export function formatElapsed(totalSeconds: number) {
  const seconds = Math.max(0, Math.floor(totalSeconds))
  const minutes = Math.floor(seconds / 60)
  const rest = seconds % 60
  return `${String(minutes).padStart(2, '0')}:${String(rest).padStart(2, '0')}`
}
