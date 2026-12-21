# Learning Tracker API

The browser calls only Spring Boot on `http://localhost:8081`. Send `Authorization: Bearer <jwt>` on every endpoint except health, register, and login.

Scoring, the advance-or-repeat decision, and stored history stay in Spring Boot. AI and the optional Python service sit behind `IAIService` and are not called from React.

## Health

| Method | Path | Auth | Result |
|---|---|---|---|
| GET | `/api/health` | No | Service name, `UP`, and checkpoint |

## Authentication

| Method | Path | Auth | Body | Result |
|---|---|---|---|---|
| POST | `/api/auth/register` | No | `name`, `email`, `password` | `201` when the email is new |
| POST | `/api/auth/login` | No | `email`, `password` | JWT |
| GET | `/api/auth/me` | Yes | | Signed-in name and email |

A duplicate email returns `409`. A wrong password returns `401`. Other APIs reject a missing or invalid token with `401`.

## Aim and plan

| Method | Path | Auth | Body | Result |
|---|---|---|---|---|
| POST | `/api/aims` | Yes | `title`, `endDate`, `dailyMinutes` | One active aim |
| GET | `/api/aims/active` | Yes | | Active aim and today’s task |
| PUT | `/api/aims/{aimId}` | Yes | `endDate`, `dailyMinutes` | Updated aim, before confirm |
| POST | `/api/aims/{aimId}/archive` | Yes | | Archives the aim |
| POST | `/api/aims/{aimId}/plan` | Yes | | Ordered topic draft |
| GET | `/api/aims/{aimId}/plan` | Yes | | Current plan |
| PUT | `/api/aims/{aimId}/plan` | Yes | `topics` with order, title, minutes | Edited draft |
| POST | `/api/aims/{aimId}/plan/confirm` | Yes | Optional `topics` | Confirmed plan and first daily task |
| POST | `/api/aims/worked-week` | Yes | | Seeds Learn SQL joins with the worked week |

Rules: end date after today, daily minutes 10 to 120, at least one topic, one active aim.

## Daily study

| Method | Path | Auth | Body | Result |
|---|---|---|---|---|
| GET | `/api/aims/{aimId}/today` | Yes | | Today’s task, repeat flag, missed questions |
| GET | `/api/aims/{aimId}/today/quiz` | Yes | | 3 to 5 questions, four options, no correct index |
| POST | `/api/aims/{aimId}/today/quiz` | Yes | `answers` with question id, selected index, flagged | Score, pass or fail, correct option, reason |
| POST | `/api/aims/{aimId}/today/note` | Yes | `text` | `CLEAR` or `VAGUE`, then `ADVANCE` or `REPEAT` |
| GET | `/api/aims/{aimId}/today/progress` | Yes | | Score, note result, decision, progress line |

Rules: 60% or higher passes. Flagged questions are left out of the score. An attempt needs at least 3 valid questions. An empty note is rejected. A note under 20 words, or only `done`, `revised`, or `I studied`, is `VAGUE`. Pass and `CLEAR` advance. Fail or `VAGUE` repeats with a shorter task. The progress service uses the quiz score and the note result.

## History and plan edits

| Method | Path | Auth | Body | Result |
|---|---|---|---|---|
| GET | `/api/aims/{aimId}/dashboard` | Yes | | History, today’s card, latest score, progress line |
| GET | `/api/aims/{aimId}/calendar` | Yes | | Past days with advanced, repeated, or missed |
| PUT | `/api/aims/{aimId}/plan/remaining` | Yes | `topicIds` in the new order | Reordered remaining topics |
| POST | `/api/aims/{aimId}/plan/topics/{topicId}/split` | Yes | `topics` with title and minutes | Split remaining topic |

Rules: the unfinished topic stays next. Advanced topics and past calendar days stay as they were. A split needs two or more topics, each within the daily minutes. A missed day keeps the unfinished topic.

## Share and notifications

| Method | Path | Auth | Result |
|---|---|---|---|
| GET | `/api/aims/{aimId}/progress-share` | Yes | Topic, score, note sentence, progress line, WhatsApp URL |
| GET | `/api/aims/{aimId}/notifications` | Yes | Recent reminder and progress notifications |

The progress line contains the topic, the quiz score, and one note sentence. The WhatsApp URL is `https://wa.me/?text=<encoded_progress_line>`.

## Optional Python AI service

Spring Boot can call `http://127.0.0.1:8090` when `app.ai.provider=python`:

| Method | Path | Result |
|---|---|---|
| GET | `/health` | Python service status |
| POST | `/plan` | Ordered topics |
| POST | `/quiz` | Questions for today’s topic |
| POST | `/note` | Note review and one sentence |

If Python is off, Spring Boot uses the local adapter. React still calls only Spring Boot.
