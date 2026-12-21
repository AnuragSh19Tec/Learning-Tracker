# Learning Tracker plan

The build sequence is in [ROADMAP.md](ROADMAP.md). That roadmap is the checkpoint list. This plan keeps the product rules.

## Goal

Build a personal Learning Tracker with a React frontend and a Spring Boot backend. The learner sets one study aim, studies one topic a day, answers a short quiz, writes a learning note, and sees the next task. AI is added after that loop works. Python comes after Spring Boot and React.

## What the learner can do

- Register and log in.
- Create one active aim with an end date and daily minutes.
- Review and confirm an ordered topic plan.
- Open the dashboard on the aim history when study days already exist.
- See today’s task on its own card.
- Open a calendar of advanced, repeated, and missed days.
- Take 3 to 5 multiple-choice questions.
- On a repeat day, see a shorter task and the questions missed last time.
- Write a learning note.
- Copy or share the daily progress line.
- After the aim starts, reorder or split only the topics still left.

## Stack

- Frontend: React, Vite, TypeScript.
- Backend: Spring Boot, REST, Spring Security, JWT.
- Database: relational SQL. MySQL is available on this machine.
- AI: Gemini or Groq, called only by the backend. OpenAI is optional. Without a key, the local adapter still produces the plan, quiz, and note review.
- Python: a later service. Spring Boot keeps the rules and calls Python through the AI interface.
- API list: [API.md](API.md).

## Architecture

```text
React + Vite + TypeScript
        |
        |  JWT + REST
        v
Spring Boot
  controllers
  services
  rules
  repositories
  notification adapters
  AI interface
        |
        +--> SQL database
        +--> Gemini or Groq
        +--> later: Python AI service
```

Rules that stay in Spring Boot:

- A learner has only one active aim.
- A quiz score of 60% or higher is a pass.
- A flagged question is left out of the score.
- An attempt needs at least 3 valid questions.
- An empty note is rejected.
- A note under 20 words, or a note that only says "done", "revised", or "I studied", is VAGUE.
- A pass and a CLEAR note advance to the next topic.
- A fail or a VAGUE note repeats the topic with a shorter task.
- A repeat day shows the questions missed on the previous attempt.
- A missed day keeps the unfinished topic and the missed questions.
- End date must be after today.
- Daily minutes must be between 10 and 120.
- Before confirm, the whole plan can be edited.
- After start, only topics still left can be reordered or split.
- Topics that already advanced, and days already on the calendar, stay as they are.
- The unfinished topic stays next until it advances.

AI may draft the plan, write the day’s questions, review the note, and write the progress sentence. The quiz engine produces the score. The progress service uses the score and the note result. It does not ask the model whether to advance.

## Screens

1. Login and sign up.
2. Dashboard: aim, days left, history, today’s task card, latest score, note result, streak, progress line.
3. Aim setup and plan confirm.
4. Topics still left: reorder and split.
5. Daily study: task, quiz, missed questions on a repeat day, learning note.
6. Outcome calendar, separate from today’s task card.
7. Progress share: copy the line or open the WhatsApp link.

## First APIs

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/aims`
- `POST /api/aims/{aimId}/plan`
- `POST /api/aims/{aimId}/plan/confirm`
- `GET /api/aims/{aimId}/today`
- `GET /api/aims/{aimId}/today/quiz`
- `POST /api/aims/{aimId}/today/quiz`
- `POST /api/aims/{aimId}/today/note`
- `GET /api/aims/{aimId}/today/progress`
- `GET /api/aims/{aimId}/dashboard`
- `GET /api/aims/{aimId}/calendar`
- `PUT /api/aims/{aimId}/plan/remaining`
- `POST /api/aims/{aimId}/plan/topics/{topicId}/split`
- `GET /api/aims/{aimId}/progress-share`
- `GET /api/aims/{aimId}/notifications`

## Core types

Aim, Topic, StudyPlan, DailyTask, Question, Attempt, LearningNote, ProgressDecision, ProgressReport, StudyDay, MissedQuestion.

Services depend on interfaces: plan generator, quiz generator, note reviewer, notification service, and AI service.

## Worked week

Use this history as the acceptance example for Learn SQL joins, 20 minutes a day.

| Day | Topic | Outcome |
|---|---|---|
| 1 | Inner join | Advanced |
| 2 | Left join | Advanced |
| 3 | Right join | Repeated |
| 4 | Right join | Missed |
| 5 | Right join | Advanced |
| 6 | Full join | Advanced |
| 7 | Join with filters | Advanced |

Today’s card stays separate, for example Practice set, 20 minutes, pending. Day 5 is the repeat study day: a shorter task, and the Right join questions missed on day 3.

## Build order

1. Add this plan and the flowcharts, then keep each later change in Git.
2. Scaffold Spring Boot: health check, MySQL, migrations, layered packages.
3. Scaffold React with Vite and TypeScript: login page shell and API base URL.
4. Authentication: register, login, JWT, protected routes.
5. Aim and plan: create, confirm, first daily task.
6. Daily loop: task, quiz, score, note, advance or repeat.
7. Dashboard history, outcome calendar, missed questions, and edits to topics still left. Seed the worked week.
8. Notifications: console, email, WhatsApp share link.
9. AI adapters behind the backend interface.
10. Python service, after the Spring Boot and React flow is stable. Spring Boot keeps scoring and the progress decision.
11. Tests, API documentation, and small commits.

## Done when

- A learner can finish one study day from login to the next task.
- A week-old aim opens on the history above, with today’s task on its own card.
- The calendar shows the same outcomes and stays separate from that card.
- A repeat day shows the missed questions and a shorter task.
- Topics still left can be reordered or split, and past days stay unchanged.
- The frontend never holds the AI key.
