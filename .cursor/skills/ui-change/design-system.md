# Learning Tracker design system

Use the existing files. Do not invent a parallel system.

## Sources

| Role | File |
|---|---|
| Tokens, type, focus, reduced motion | `frontend/src/index.css` |
| Layout, buttons, forms, topic lists | `frontend/src/App.css` |
| Routes and auth gate | `frontend/src/App.tsx` |
| Nav | `frontend/src/AppShell.tsx` |
| API and JWT | `frontend/src/api.ts` |
| Reorder helper | `frontend/src/reorder.ts` |

## Tokens

Colors, radii, and shadow are CSS variables on `:root` in `frontend/src/index.css`. Use those variables. Do not add raw hex in page files.

The Unslop detector may flag those `:root` hex values as `DS-2a`. That file is the token source. Leave the definitions there and consume the variables everywhere else.

Shared measures already in use:

- Control height: `44px`
- Control radius: `var(--radius-control)`
- Card radius: `var(--radius-card)`
- Page width: `.page` and `.page-wide`

## Controls

Defined in `frontend/src/App.css`:

- Primary: `button` and `.button-link`
- Secondary: `button.secondary`
- Quiet: `button.ghost`
- Stable width: `.button-stable`
- Groups: `.actions`, `.topic-actions`, `.session-actions`

Keep button height, padding, and alignment on the shared rules. Fix alignment in the shared class when more than one screen uses it.

## Screens

| Screen | Route | File |
|---|---|---|
| Login | `/login` | `frontend/src/pages/LoginPage.tsx` |
| Signup | `/signup` | `frontend/src/pages/SignupPage.tsx` |
| Dashboard | `/dashboard` | `frontend/src/pages/DashboardPage.tsx` |
| Create goal | `/aims/new` | `frontend/src/pages/AimSetupPage.tsx` |
| Plan | `/aims/:aimId/plan` | `frontend/src/pages/PlanPage.tsx` |
| Today | `/aims/:aimId/today` | `frontend/src/pages/TodayStudyPage.tsx` |
| Quiz | `/aims/:aimId/quiz` | `frontend/src/pages/QuizPage.tsx` |
| Notes | `/aims/:aimId/notes` | `frontend/src/pages/NotesPage.tsx` |
| Remaining topics | `/aims/:aimId/remaining` | `frontend/src/pages/RemainingTopicsPage.tsx` |
| Calendar | `/aims/:aimId/calendar` | `frontend/src/pages/CalendarPage.tsx` |
| Share | `/aims/:aimId/share` | `frontend/src/pages/ProgressSharePage.tsx` |

## Lists

`.topic-list` rows are wrapping flex rows. Plan and remaining-topic pages already support drag through `dragIndex`, `moveItem`, and `.drag-handle`.

Review checklist still requires keyboard reorder before confirm. See `.cursor/skills/pr-review/checklist.md`.

## Local servers

- Frontend: `http://localhost:5173`
- Backend: `http://localhost:8081`
