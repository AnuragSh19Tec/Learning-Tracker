const TOKEN_KEY = 'learning-tracker-token'

export type MeResponse = {
  id: string
  name: string
  email: string
}

export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

export function setToken(token: string) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function clearToken() {
  localStorage.removeItem(TOKEN_KEY)
}

async function readMessage(response: Response) {
  try {
    const body = (await response.json()) as { message?: string }
    return body.message ?? 'Request failed'
  } catch {
    return 'Request failed'
  }
}

export async function register(name: string, email: string, password: string) {
  const response = await fetch('/api/auth/register', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ name, email, password }),
  })
  if (!response.ok) {
    throw new Error(await readMessage(response))
  }
}

export async function login(email: string, password: string) {
  const response = await fetch('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password }),
  })
  if (!response.ok) {
    throw new Error(await readMessage(response))
  }
  const body = (await response.json()) as { token: string }
  setToken(body.token)
}

async function authorized(path: string, init: RequestInit = {}) {
  const token = getToken()
  if (!token) {
    throw new Error('Authentication required')
  }
  const headers = new Headers(init.headers)
  headers.set('Authorization', `Bearer ${token}`)
  if (init.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json')
  }
  const response = await fetch(path, { ...init, headers })
  if (response.status === 401) {
    clearToken()
  }
  if (!response.ok) {
    throw new Error(await readMessage(response))
  }
  if (response.status === 204) {
    return null
  }
  return response.json()
}

export type Topic = {
  id?: string
  order: number
  title: string
  minutes: number
  status?: string
}

export type PlanResponse = {
  status: string
  topics: Topic[]
  overflow?: string[]
}

export type ActiveAim = {
  aimId: string
  title: string
  endDate: string
  dailyMinutes: number
  status: string
  planStatus: string | null
  today: { topic: string; task: string; minutes: number; status: string } | null
}

const LAST_AIM_KEY = 'learning-tracker-last-aim'

export function rememberAim(aimId: string) {
  localStorage.setItem(LAST_AIM_KEY, aimId)
}

export function lastAimId() {
  return localStorage.getItem(LAST_AIM_KEY)
}

export async function fetchAims() {
  return (await authorized('/api/aims')) as ActiveAim[]
}

export async function fetchActiveAim() {
  const token = getToken()
  if (!token) {
    throw new Error('Authentication required')
  }
  const response = await fetch('/api/aims/active', {
    headers: { Authorization: `Bearer ${token}` },
  })
  if (response.status === 404) {
    return null
  }
  if (!response.ok) {
    throw new Error(await readMessage(response))
  }
  return (await response.json()) as ActiveAim
}

export async function archiveAim(aimId: string) {
  await authorized(`/api/aims/${aimId}/archive`, { method: 'POST' })
}

export async function createAim(title: string) {
  return (await authorized('/api/aims', {
    method: 'POST',
    body: JSON.stringify({ title }),
  })) as { aimId: string; status: string }
}

export async function generatePlan(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/plan`, { method: 'POST' })) as PlanResponse
}

export async function fetchPlan(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/plan`)) as PlanResponse
}

export async function savePlan(aimId: string, topics: Topic[]) {
  return (await authorized(`/api/aims/${aimId}/plan`, {
    method: 'PUT',
    body: JSON.stringify({ topics }),
  })) as PlanResponse
}

export async function confirmPlan(aimId: string, topics: Topic[]) {
  return (await authorized(`/api/aims/${aimId}/plan/confirm`, {
    method: 'POST',
    body: JSON.stringify({ topics }),
  })) as ActiveAim
}

export type TodayStudy = {
  taskId: string
  topic: string
  task: string
  minutes: number
  status: string
  taskDate: string
  repeatDay: boolean
  quizSubmitted: boolean
  quizPassed: boolean
  noteSubmitted: boolean
  sessionStatus: string
  elapsedSeconds: number
  decision: string | null
  nextTask: { topic: string; task: string; minutes: number; status: string } | null
  missedQuestions: { prompt: string; options: string[] }[]
}

export type StudyDay = {
  date: string
  topic: string
  outcome: string
}

export type Dashboard = {
  aimId: string
  title: string
  endDate: string
  dailyMinutes: number
  daysLeft: number
  planStatus: string
  history: StudyDay[]
  today: { topic: string; task: string; minutes: number; status: string } | null
  latestScore: number | null
  noteResult: string | null
  streak: number
  progressLine: string | null
}

export type ProgressShare = {
  topic: string
  scorePercent: number
  noteSentence: string
  progressLine: string
}

export type QuizQuestion = {
  id: string
  order: number
  prompt: string
  options: string[]
}

export type QuestionResult = {
  questionId: string
  prompt: string
  selectedIndex: number | null
  correctIndex: number
  correctOption: string
  reason: string
  flagged: boolean
  correct: boolean
}

export type QuizResult = {
  scorePercent: number
  passed: boolean
  validQuestionCount: number
  results: QuestionResult[]
}

export type QuizResponse = {
  submitted: boolean
  questions: QuizQuestion[]
  result: QuizResult | null
}

export type NoteResult = {
  result: string
  wordCount: number
  sentence: string
  decision: string
  nextTask: { topic: string; task: string; minutes: number; status: string } | null
}

export type ProgressResult = {
  topic: string
  scorePercent: number
  passed: boolean
  noteResult: string
  noteSentence: string
  decision: string
  progressLine: string
  nextTask: { topic: string; task: string; minutes: number; status: string } | null
}

export async function fetchToday(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/today`)) as TodayStudy
}

export async function startSession(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/today/session/start`, { method: 'POST' })) as TodayStudy
}

export async function stopSession(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/today/session/stop`, { method: 'POST' })) as TodayStudy
}

export async function finishSession(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/today/session/finish`, { method: 'POST' })) as TodayStudy
}

export async function fetchQuiz(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/today/quiz`)) as QuizResponse
}

export async function submitQuiz(
  aimId: string,
  answers: { questionId: string; selectedIndex: number | null; flagged: boolean }[],
) {
  return (await authorized(`/api/aims/${aimId}/today/quiz`, {
    method: 'POST',
    body: JSON.stringify({ answers }),
  })) as QuizResult
}

export async function retryQuiz(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/today/quiz/retry`, { method: 'POST' })) as QuizResponse
}

export async function submitNote(aimId: string, text: string) {
  return (await authorized(`/api/aims/${aimId}/today/note`, {
    method: 'POST',
    body: JSON.stringify({ text }),
  })) as NoteResult
}

export async function fetchProgress(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/today/progress`)) as ProgressResult
}

export type GoalOverview = {
  aim: ActiveAim
  dashboard: Dashboard | null
}

export async function fetchDashboardOverview() {
  return (await authorized('/api/dashboard')) as GoalOverview[]
}

export async function fetchDashboard(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/dashboard`)) as Dashboard
}

export async function fetchProgressShare(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/progress-share`)) as ProgressShare
}

export async function fetchCalendar(aimId: string) {
  return (await authorized(`/api/aims/${aimId}/calendar`)) as { days: StudyDay[] }
}

export async function seedWorkedWeek() {
  return (await authorized('/api/aims/worked-week', { method: 'POST' })) as ActiveAim
}

export async function saveRemaining(aimId: string, topicIds: string[]) {
  return (await authorized(`/api/aims/${aimId}/plan/remaining`, {
    method: 'PUT',
    body: JSON.stringify({ topicIds }),
  })) as PlanResponse
}

export async function splitTopic(aimId: string, topicId: string, topics: { title: string; minutes: number }[]) {
  return (await authorized(`/api/aims/${aimId}/plan/topics/${topicId}/split`, {
    method: 'POST',
    body: JSON.stringify({ topics }),
  })) as PlanResponse
}

export async function fetchMe() {
  const token = getToken()
  if (!token) {
    throw new Error('Authentication required')
  }
  const response = await fetch('/api/auth/me', {
    headers: { Authorization: `Bearer ${token}` },
  })
  if (!response.ok) {
    clearToken()
    throw new Error(await readMessage(response))
  }
  return (await response.json()) as MeResponse
}
