# Learning Tracker technical notes

This page is the technical map of the application. Learner steps are in [GUIDE.md](GUIDE.md). Pictures of the flow are in [FLOWCHARTS.md](FLOWCHARTS.md). The endpoint list is in [API.md](API.md).

## Stack

| Part | Choice | Role |
|---|---|---|
| Frontend | React 19, Vite, TypeScript | Screens only. Calls Spring Boot |
| Backend | Spring Boot 4, Java 21 | Auth, rules, scoring, history, AI calls |
| Database | MySQL `learning_tracker` | Users, goals, plans, tasks, quizzes, notes, history |
| Auth | JWT | Sent as `Authorization: Bearer <token>` |
| AI | `IAIService` | Local, Gemini, Groq, OpenAI, or Python |
| Python | Optional service on port 8090 | Same AI jobs, still behind Spring Boot |

## Ports and URLs

| Service | URL |
|---|---|
| Frontend | `http://localhost:5173` |
| Backend | `http://localhost:8081` |
| Health | `http://localhost:8081/api/health` |
| Python AI, optional | `http://127.0.0.1:8090` |
| MySQL | `127.0.0.1:3306` |

Vite proxies `/api` to `http://localhost:8081`. The backend uses 8081 because 8080 is already used on this machine.

## Architecture

```text
Browser
  React + Vite + TypeScript
        |
        |  JWT + REST  /api
        v
Spring Boot :8081
  controllers
  services
  StudyRules
  repositories
  notification adapters
  IAIService
        |
        +--> MySQL
        +--> local adapter
        +--> Gemini / Groq / OpenAI
        +--> optional Python :8090
```

Rules that stay in Spring Boot:

- Quiz scoring
- Pass mark of 60%
- Requiz after a fail
- Required notes after a pass
- Advance to the next topic
- Stored history

AI may draft the plan, write questions, review notes, and write one progress sentence. The model does not decide the score or whether to advance.

## Repo layout

```text
Learning-Tracker/
  README.md
  docs/           guide, flowcharts, technical notes, API, plan, roadmap
  frontend/       React app
  backend/        Spring Boot app
  python-ai/      optional Python AI service
```

Important frontend files:

- `frontend/src/App.tsx` routes
- `frontend/src/api.ts` backend calls
- `frontend/src/pages/` screens

Important backend files:

- `backend/src/main/java/com/learningtracker/api/` REST controllers
- `backend/src/main/java/com/learningtracker/service/StudyService.java` session, quiz, requiz, notes
- `backend/src/main/java/com/learningtracker/service/StudyRules.java` pass mark and plan rules
- `backend/src/main/java/com/learningtracker/ai/IAIService.java` AI boundary

## Screens and routes

| Route | Screen |
|---|---|
| `/login` | Log in |
| `/signup` | Sign up |
| `/dashboard` | Active goals and past goals |
| `/aims/new` | Create a goal from a topic |
| `/aims/:aimId/plan` | Review, edit, drag, confirm |
| `/aims/:aimId/today` | Timer, Stop, Finish |
| `/aims/:aimId/quiz` | Quiz, result, Requiz |
| `/aims/:aimId/notes` | Required notes, then next topic |
| `/aims/:aimId/remaining` | Reorder or split remaining topics |
| `/aims/:aimId/calendar` | Past day outcomes |
| `/aims/:aimId/share` | Progress line and WhatsApp link |

## Study rules

- Several goals may stay active. Each goal has its own plan, session, quiz, and notes.
- Title-only create defaults the end date to today plus 14 days and daily minutes to 20.
- End date must be after today. Daily minutes must be 10 to 120.
- Before confirm, the whole plan can be edited and reordered.
- After start, only remaining topics can be reordered or split. The unfinished topic stays first.
- The quiz stays locked until the study session is finished.
- A quiz has 3 to 5 questions. Flagged questions stay out of the score. An attempt needs at least 3 valid questions.
- 60% or higher passes. Below 60%, the learner requizzes with a new set.
- Notes stay closed until the latest attempt passed. An empty note is rejected.
- A note under 20 words, or only `done`, `revised`, or `I studied`, is `VAGUE`. After a pass, `VAGUE` still advances.
- A missed calendar day keeps the unfinished topic.
- Archived goals stay on the dashboard as past goals and are read-only.

## Session states

| State | Meaning |
|---|---|
| `IDLE` | Session not started |
| `RUNNING` | Timer is counting |
| `PAUSED` | Stop was pressed |
| `FINISHED` | Finish was pressed. The quiz can open |

## Config

Committed defaults live in `backend/src/main/resources/application.properties`.

Local secrets live in `backend/src/main/resources/application-local.properties`. That file is gitignored. Start from `application-local.properties.example`.

| Property | Purpose |
|---|---|
| `spring.datasource.password` | MySQL password |
| `app.jwt.secret` | JWT signing secret, at least 32 characters |
| `app.ai.provider` | `local`, `gemini`, `groq`, `openai`, or `python` |
| `app.ai.gemini.api-key` | Gemini key, backend only |
| `app.ai.python.base-url` | Python service URL |

Hibernate `ddl-auto=update` adds missing tables and columns on startup.

## Tests

```powershell
cd backend
.\mvnw.cmd test
```

Backend tests force the local AI adapter so they do not depend on a live model key.

```powershell
cd python-ai
python test_app.py
```

## Security notes

- React never holds the AI key.
- Every study API except health, register, and login needs a JWT.
- Quiz GET does not return the correct option. The backend scores the submit.
- Do not commit `application-local.properties`.
