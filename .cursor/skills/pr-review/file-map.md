# Learning Tracker file map

Use this to decide which review sections apply. Read the matching files. Do not review the whole repo for a small diff.

## Frontend

| Behavior | Files |
|---|---|
| Routes and auth gate | `frontend/src/App.tsx` |
| Signed-in and signed-out nav | `frontend/src/AppShell.tsx` |
| API calls and JWT storage | `frontend/src/api.ts` |
| Dashboard, archive, past goals | `frontend/src/pages/DashboardPage.tsx` |
| Topic-only create | `frontend/src/pages/AimSetupPage.tsx` |
| Plan edit, drag, confirm | `frontend/src/pages/PlanPage.tsx`, `frontend/src/reorder.ts` |
| Timer, Stop, Finish | `frontend/src/pages/TodayStudyPage.tsx` |
| Quiz and Requiz | `frontend/src/pages/QuizPage.tsx` |
| Required notes | `frontend/src/pages/NotesPage.tsx` |
| Remaining topics | `frontend/src/pages/RemainingTopicsPage.tsx` |
| Calendar | `frontend/src/pages/CalendarPage.tsx` |
| Progress share | `frontend/src/pages/ProgressSharePage.tsx` |
| Login and signup | `frontend/src/pages/LoginPage.tsx`, `frontend/src/pages/SignupPage.tsx` |

## Backend

| Behavior | Files |
|---|---|
| Auth and JWT | `AuthController.java`, `AuthService.java`, `JwtService.java`, `JwtAuthFilter.java`, `SecurityConfig.java` |
| Goals, plan, archive | `AimController.java`, `AimService.java` |
| Session, quiz, requiz, notes | `TodayController.java`, `StudyService.java`, `DailyTask.java` |
| Pass mark and plan limits | `StudyRules.java` |
| Quiz lock on generate/retry/submit | `DailyTaskRepository.findByAimIdAndStatusForUpdate` |
| History, calendar, share | `HistoryController.java`, `HistoryService.java` |
| AI boundary | `ai/IAIService.java`, `ai/FallbackAIService.java`, `config/AiConfig.java` |
| Ownership | `AimRepository.findByIdAndUserId` |

## Other

| Behavior | Files |
|---|---|
| Optional Python AI | `python-ai/app.py` |
| Local secrets example | `backend/src/main/resources/application-local.properties.example` |
| Product rules | `docs/PLAN.md` |
| Endpoints | `docs/API.md` |
