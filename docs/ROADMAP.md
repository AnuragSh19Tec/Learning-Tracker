# Learning Tracker roadmap

This roadmap divides the project into checkpoints. Work moves to the next checkpoint only after the current one meets its done criteria.

Stack for the first build: React with Vite and TypeScript, and Spring Boot. AI comes after the daily study loop works. Python comes after that, behind the same backend AI interface.

The browser talks only to Spring Boot. Quiz scoring, the repeat-or-advance rule, and stored history stay in Spring Boot.

## Checkpoint map

| Checkpoint | Name | Result |
|---|---|---|
| 1 | Foundation | Both apps run, and the React screen can read the Spring Boot health API |
| 2 | Database and authentication | A learner can register, log in, and receive a JWT |
| 3 | Aim and study plan | Several active aims can be created, planned, edited, and confirmed |
| 4 | Daily study loop | Task, quiz, note, score, and advance or repeat work for one day |
| 5 | History and plan edits | Dashboard history, calendar, missed questions, and topics still left |
| 6 | Notifications and share | Reminders and the daily progress line |
| 7 | AI assistant | Plan, questions, and note review go through the backend AI interface |
| 8 | Python service | Python can sit behind that same AI interface |
| 9 | Tests, API docs, and handoff | Rules are tested, APIs are documented, and the worked week passes |

Current stop: **Checkpoint 9**, now implemented. The worked week is the acceptance check.

## Frontend schedule

The frontend is built in the same checkpoints as the backend. Each stop adds the screens that call the APIs finished in that stop. React does not wait until the end.

| Checkpoint | Frontend work | Status |
|---|---|---|
| 1 | Foundation screen that shows backend health | Done |
| 2 | Sign up, login, and a placeholder dashboard | Done |
| 3 | Aim setup, plan review, and confirm | Done |
| 4 | Today’s task, quiz, result, and learning note | Done |
| 5 | Dashboard history, outcome calendar, repeat-day missed questions, and topics still left | Done |
| 6 | Progress line with copy and WhatsApp share | Done |
| 7 | Same screens, now backed by AI on the server | Done |
| 8 | No new screens. React still calls only Spring Boot | Done |
| 9 | Check every screen against the worked week | Done |

Frontend stack: React, Vite, and TypeScript. The app lives in `frontend/`.

---

## Checkpoint 1 — Foundation

### Purpose

Create the two applications and the connection between them. No learner data is stored yet.

### In scope

- `backend/` Spring Boot app on port 8081. Port 8080 is already used on this machine.
- `frontend/` React, Vite, and TypeScript app on port 5173.
- Layered backend packages ready for later checkpoints: `api`, `service`, `config`.
- `GET /api/health` returns the service name and status.
- CORS and the Vite proxy allow the frontend to call the backend.
- A foundation screen shows whether the backend is reachable.
- README instructions for running both apps.

### Frontend

- One React page in `frontend/`.
- It calls `GET /api/health` and shows the backend status.

### Out of scope

- MySQL tables, login, aims, quiz, AI, and Python.

### Tasks

1. Generate the Spring Boot project with Java 21 and the web starter.
2. Add the health API and a CORS configuration for `http://localhost:5173`.
3. Generate the React, Vite, and TypeScript project.
4. Add a foundation page that calls `GET /api/health`.
5. Start both apps and confirm the page shows the backend status.

### Done when

- Spring Boot starts and `GET /api/health` returns `UP`.
- The React app starts.
- The foundation screen shows the backend status from that API.
- No login or study feature is required yet.

---

## Checkpoint 2 — Database and authentication

### Purpose

Store learners in MySQL and protect later APIs with JWT.

### In scope

- MySQL database `learning_tracker`.
- Tables: `users`.
- `POST /api/auth/register` with name, email, and password.
- `POST /api/auth/login` returns a JWT.
- Password hashing.
- React screens for sign up and login.
- The JWT is stored by the frontend and sent on later API calls.
- A signed-in learner reaches a placeholder dashboard. Exit clears the session.

### Frontend

- Sign up screen.
- Login screen.
- Placeholder dashboard after login.
- The JWT is kept in the browser and sent with later API calls.
- Exit clears the token and returns to login.

### Rules

- Email is unique.
- A wrong password is rejected.
- APIs other than register, login, and health require a valid JWT.

### Done when

- A new learner can register and log in from the React screens.
- The dashboard placeholder opens only after login.
- A request without a token is rejected by the backend.

---

## Checkpoint 3 — Aim and study plan

### Purpose

Let the learner set one or more study aims and confirm an ordered plan for each.

### In scope

- Tables: `aims`, `study_plans`, `topics`.
- `POST /api/aims` with title, end date, and daily minutes.
- Update end date or daily minutes.
- Archive an aim.
- Several aims may be `ACTIVE` at the same time. Each aim keeps its own plan.
- `POST /api/aims/{aimId}/plan` proposes ordered topics.
- The plan stays editable until confirm.
- `POST /api/aims/{aimId}/plan/confirm` saves the plan and creates the first daily task.
- The plan generator drafts ordered topics from the aim title and date window. The worked week keeps Learn SQL joins as fixture history.

### Rules

- End date must be after today.
- Daily minutes must be between 10 and 120.
- The plan must contain at least one topic.
- A new aim may be created while another aim is active.

### Frontend

- Aim setup: title, end date, daily minutes.
- Plan review: ordered topics, edit, confirm.
- After confirm, the first topic is shown as ready for the daily loop.

### Done when

- The learner can create several aims, review and edit each plan, confirm it, and see that aim’s first topic ready for the daily loop.

---

## Checkpoint 4 — Daily study loop

### Purpose

Complete one study day from today’s task to the next task.

### In scope

- Tables: `daily_tasks`, `questions`, `attempts`, `learning_notes`, `progress_decisions`.
- `GET /api/aims/{aimId}/today`
- `GET /api/aims/{aimId}/today/quiz`
- `POST /api/aims/{aimId}/today/quiz`
- `POST /api/aims/{aimId}/today/note`
- `GET /api/aims/{aimId}/today/progress`
- Each question has four options and one correct index from 0 to 3.
- After submit, the response includes the correct option and a one-line reason.
- The learner can flag a bad question.
- A local quiz generator supplies 3 to 5 questions until AI is added.

### Rules

- Score of 60% or higher is a pass.
- Score below 60% forces `REPEAT`.
- A flagged question is left out of the score.
- An attempt needs at least 3 valid questions.
- An empty note is rejected.
- A note under 20 words is `VAGUE`.
- Notes that only say "done", "revised", or "I studied" are `VAGUE`.
- Pass and `CLEAR` note: `ADVANCE`.
- Fail or `VAGUE` note: `REPEAT` with a shorter task.
- The progress service uses the quiz score and the note result. It does not ask a model whether to advance.

### Frontend

- Today’s task.
- Quiz with four options.
- Result with the correct option and a one-line reason.
- Flag a bad question.
- Learning note and the `CLEAR` or `VAGUE` result.
- Next task after the advance or repeat decision.

### Done when

- One full day can be completed in the browser.
- A passing score and a clear note advance the topic.
- A weak score or a vague note creates a shorter repeat task.

---

## Checkpoint 5 — History and plan edits

### Purpose

Show stored days and allow limited edits after the aim has started.

### In scope

- Tables: `study_days`, `missed_questions`.
- `GET /api/aims/{aimId}/dashboard`
- `GET /api/aims/{aimId}/calendar`
- `PUT /api/aims/{aimId}/plan/remaining`
- `POST /api/aims/{aimId}/plan/topics/{topicId}/split`
- Seed the worked week for Learn SQL joins.
- Dashboard opens with history when study days already exist.
- Today’s task stays on its own card.
- Calendar is a separate view. Each past day shows the topic and one outcome: advanced, repeated, or missed.
- A repeat day shows the questions missed last time, plus the shorter task.
- A missed day keeps the unfinished topic and the missed questions.
- After start, only topics still left can be reordered or split.

### Frontend

- Dashboard history for an aim that is already underway.
- Today’s task on its own card, separate from that history.
- Outcome calendar with advanced, repeated, and missed days.
- Repeat day shows the shorter task and the questions missed last time.
- Topics still left: reorder and split.

### Worked week

| Day | Topic | Outcome |
|---|---|---|
| 1 | Inner join | Advanced |
| 2 | Left join | Advanced |
| 3 | Right join | Repeated |
| 4 | Right join | Missed |
| 5 | Right join | Advanced |
| 6 | Full join | Advanced |
| 7 | Join with filters | Advanced |

Today’s card is separate, for example Practice set, 20 minutes, pending. Day 5 is the repeat study day: a shorter task, and the Right join questions missed on day 3.

### Rules

- The unfinished topic stays next until it advances.
- Topics that already advanced cannot be reordered, split, or removed.
- A split replaces one remaining topic with two or more topics, each within the daily minutes.
- Past calendar days stay as they were.
- Reorder and split do not ask the model for a new plan.

### Done when

- The seeded week opens on the dashboard history.
- The calendar shows the same outcomes and stays separate from today’s card.
- A repeat day shows the missed questions.
- Remaining topics can be reordered or split, and day 1 to day 7 stay unchanged.

---

## Checkpoint 6 — Notifications and share

### Purpose

Remind the learner and produce one shareable progress line.

### In scope

- Notification types: daily study reminder, repeat-topic alert, aim ending within 3 days, daily progress line ready.
- `INotificationService` with console, email, and WhatsApp implementations.
- Console notifications work without an email account.
- WhatsApp share link: `https://wa.me/?text=<encoded_progress_line>`.
- The progress line contains the topic, the quiz score, and one sentence from the note.
- The score comes from the quiz engine.

### Frontend

- Show the daily progress line.
- Copy the line.
- Open the WhatsApp share link.

### Done when

- After a completed day, the learner can copy the line or open the WhatsApp link.
- A console reminder can be produced for the daily study reminder.

---

## Checkpoint 7 — AI assistant

### Purpose

Use AI to draft the plan, the questions, and the note review. Application rules still make the progress decision.

### In scope

- `IAIService` with Gemini and Groq adapters. OpenAI stays optional.
- Plan, quiz, and note services depend on the interface, not on one provider.
- AI builds the ordered topic plan from title, end date, and daily minutes.
- AI writes 3 to 5 questions for today’s topic, each with four options, one correct index, and a one-line reason.
- AI reviews the note as `CLEAR` or `VAGUE` and returns one sentence for the progress line.
- API keys stay on the backend.

### Frontend

- The same plan, quiz, and note screens stay in React.
- Those screens still call Spring Boot. The AI key is not placed in the browser.

### Done when

- Changing the provider changes only the adapter.
- A plan, a quiz, and a note review can be produced through the backend.
- Advance or repeat still follows the score and the note result in application code.

---

## Checkpoint 8 — Python service

### Purpose

Add Python after the Spring Boot and React flow is stable.

### In scope

- A Python service that can draft a plan, questions, or a note review.
- Spring Boot calls Python through the same `IAIService` boundary.
- React still calls only Spring Boot.
- Scoring and the progress decision stay in Spring Boot.

### Frontend

- No new screens. React continues to call only Spring Boot.

### Done when

- The backend can use the Python service for one AI task.
- Turning Python off leaves the Spring Boot rules unchanged.

---

## Checkpoint 9 — Tests, API docs, and handoff

### Purpose

Prove the rules and leave the project runnable from the README.

### In scope

- Unit tests for aim, quiz, note, progress, missed-day, calendar, and remaining-topic rules.
- Integration tests for register, login, and one study day.
- API documentation for the endpoints in this roadmap.
- README steps for MySQL, backend, and frontend.
- The worked week is the acceptance check.

### Frontend

- Walk every screen: login, dashboard history, today’s card, quiz, repeat day, note, calendar, topic edits, and share.
- Confirm the worked week matches Checkpoint 5.

### Done when

- The rule tests pass.
- The README is enough to start the project.
- The worked week, repeat day, calendar, and topic edits match Checkpoint 5.

---

## Order of work

1. Finish Checkpoint 1 and stop.
2. Then Checkpoint 2, and so on through Checkpoint 9.
3. Do not start AI or Python before the daily loop and the history checkpoint work.
