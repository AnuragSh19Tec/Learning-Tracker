import type { ReactNode } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import { getToken } from './api'
import { AppShell } from './AppShell'
import { AimSetupPage } from './pages/AimSetupPage'
import { CalendarPage } from './pages/CalendarPage'
import { DashboardPage } from './pages/DashboardPage'
import { LoginPage } from './pages/LoginPage'
import { PlanPage } from './pages/PlanPage'
import { ProgressSharePage } from './pages/ProgressSharePage'
import { RemainingTopicsPage } from './pages/RemainingTopicsPage'
import { SignupPage } from './pages/SignupPage'
import { NotesPage } from './pages/NotesPage'
import { QuizPage } from './pages/QuizPage'
import { TodayStudyPage } from './pages/TodayStudyPage'
import './App.css'

function RequireAuth({ children }: { children: ReactNode }) {
  if (!getToken()) {
    return <Navigate to="/login" replace />
  }
  return children
}

function App() {
  return (
    <AppShell>
      <Routes>
        <Route path="/" element={<Navigate to={getToken() ? '/dashboard' : '/login'} replace />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/signup" element={<SignupPage />} />
        <Route path="/dashboard" element={<RequireAuth><DashboardPage /></RequireAuth>} />
        <Route path="/aims/new" element={<RequireAuth><AimSetupPage /></RequireAuth>} />
        <Route path="/aims/:aimId/plan" element={<RequireAuth><PlanPage /></RequireAuth>} />
        <Route path="/aims/:aimId/today" element={<RequireAuth><TodayStudyPage /></RequireAuth>} />
        <Route path="/aims/:aimId/quiz" element={<RequireAuth><QuizPage /></RequireAuth>} />
        <Route path="/aims/:aimId/notes" element={<RequireAuth><NotesPage /></RequireAuth>} />
        <Route path="/aims/:aimId/calendar" element={<RequireAuth><CalendarPage /></RequireAuth>} />
        <Route path="/aims/:aimId/remaining" element={<RequireAuth><RemainingTopicsPage /></RequireAuth>} />
        <Route path="/aims/:aimId/share" element={<RequireAuth><ProgressSharePage /></RequireAuth>} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AppShell>
  )
}

export default App
