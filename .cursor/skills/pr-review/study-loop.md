# Learning Tracker study loop

Source of truth is the code. Use this as the review map.

## Learner path

1. Sign up or log in.
2. Dashboard of active and past goals.
3. Create a goal from the topic only. Backend drafts the plan.
4. Edit, drag, or keyboard-move topics. Confirm and start.
5. Study the current topic. Timer, Stop, Finish.
6. Quiz of 3 to 5 questions. Below 60%, Requiz with a new set.
7. After a pass, required notes. Save notes, then the next topic.

## Routes

| Route | Screen | Guard |
|---|---|---|
| `/login`, `/signup` | Account | Signed out |
| `/dashboard` | Active and past goals | Signed in |
| `/aims/new` | Create goal | Signed in |
| `/aims/:aimId/plan` | Plan | Signed in |
| `/aims/:aimId/today` | Timer | Signed in. If session finished, go to quiz or notes |
| `/aims/:aimId/quiz` | Quiz | Session must be `FINISHED`. If already passed, go to notes |
| `/aims/:aimId/notes` | Notes | Session finished and latest quiz passed |
| `/aims/:aimId/remaining` | Remaining topics | Active confirmed goal |
| `/aims/:aimId/calendar` | Outcomes | Confirmed goal, including archived |
| `/aims/:aimId/share` | Notes history | Confirmed goal |

## Session states

| State | Meaning |
|---|---|
| `IDLE` | Not started |
| `RUNNING` | Timer counting |
| `PAUSED` | Stop pressed |
| `FINISHED` | Quiz may open |

## Backend study APIs

All under `/api/aims/{aimId}/today` and JWT:

- `GET /` today task and session
- `POST /session/start|stop|finish`
- `GET /quiz` and `POST /quiz`
- `POST /quiz/retry`
- `POST /note`

Quiz, retry, and submit lock the pending `DailyTask` with `findByAimIdAndStatusForUpdate`.

## Known traps

- Opening quiz before Finish must fail in the API and redirect in the UI.
- Opening notes before a pass must redirect to the quiz.
- React StrictMode can request the quiz twice. The page must ignore a cancelled load and keep the latest question IDs.
- Quiz GET returns id, order, prompt, and options only. No correct index.
- A fail stores the attempt and keeps notes closed.
- Retry replaces the current questions.
- Empty notes return 400. A VAGUE note after a pass still advances.
- `requireStartedAim` rejects archived goals with conflict. History reads stay allowed.
- `findByIdAndUserId` is the ownership check. A missing row is not found, not another user's goal.
- Each active goal has its own pending task. Do not reuse another goal's session.

## Manual walk

Use the running app when possible: frontend `http://localhost:5173`, backend `http://localhost:8081`.

Walk only the changed step and the next route. For a study-loop change, the minimum path is Finish → quiz → requiz if needed → notes → next topic.
