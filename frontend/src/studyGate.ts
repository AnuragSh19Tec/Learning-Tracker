import type { TodayStudy } from './api'

export function studyGatePath(aimId: string, task: TodayStudy, need: 'session' | 'quiz' | 'notes') {
  if (task.status !== 'PENDING') {
    return '/dashboard'
  }
  if (need === 'session') {
    if (task.sessionStatus === 'FINISHED' && task.quizPassed) {
      return `/aims/${aimId}/notes`
    }
    if (task.sessionStatus === 'FINISHED') {
      return `/aims/${aimId}/quiz`
    }
    return null
  }
  if (task.sessionStatus !== 'FINISHED') {
    return `/aims/${aimId}/today`
  }
  if (need === 'quiz' && task.quizPassed) {
    return `/aims/${aimId}/notes`
  }
  if (need === 'notes' && !task.quizPassed) {
    return `/aims/${aimId}/quiz`
  }
  return null
}
