# Learning Tracker plan

The build sequence is in [ROADMAP.md](ROADMAP.md). That roadmap is the checkpoint list. This plan keeps the product rules.

## Goal

Build a personal Learning Tracker with a React frontend and a Spring Boot backend. The learner keeps active and past goals, creates a goal from a topic, edits the drafted plan, studies the current topic with a timer, takes a quiz, requizzes until 60%, writes required notes, then moves to the next topic. AI is called only by the backend. Python comes after Spring Boot and React.

## What the learner can do

- Register and log in.
- Open a dashboard of active goals and past goals, and create a goal.
- Create a goal with the topic only. The backend drafts the plan with a default end date 14 days ahead and 20 minutes a day.
- Review, edit, drag to reorder, add, and remove topics, then Confirm and start.
- Study the current topic with a timer, Stop, and Finish.
- Take 3 to 5 multiple-choice questions after Finish.
- Below 60%, requiz with a new question set until the score is at least 60%.
- After a pass, write notes for that subtopic. Notes are required. Saving notes moves to the next topic.
- Open a calendar of advanced, repeated, and missed days.
- Copy or share the daily progress line.
- After the goal starts, reorder or split only the topics still left. The unfinished topic stays first.
- Open a past goal as read-only: plan, calendar, and notes history stay visible. Study and plan edits stay closed.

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

- A learner may keep several active goals at the same time. Each goal has its own plan, study session, calendar, and remaining topics.
- Past goals stay on the dashboard and are read-only.
- Title-only create defaults the end date to today plus 14 days and daily minutes to 20. Optional date and minutes can still be sent.
- End date must be after today.
- Daily minutes must be between 10 and 120.
- Before confirm, the whole plan can be edited and reordered.
- After start, only topics still left can be reordered or split.
- Topics that already advanced, and days already on the calendar, stay as they are.
- The unfinished topic stays next until it advances.
- The quiz stays locked until the study session is finished.
- A quiz score of 60% or higher is a pass.
- A flagged question is left out of the score.
- An attempt needs at least 3 valid questions.
- A failed quiz does not open notes. The learner requizzes with a new 3 to 5 question set until they pass.
- After a pass, notes are required. An empty note is rejected. Saving the note advances to the next topic.
- A note under 20 words, or a note that only says "done", "revised", or "I studied", is VAGUE. VAGUE no longer blocks advance.
- A missed calendar day keeps the unfinished topic.

AI may draft the plan, write the day’s questions, review the note, and write the progress sentence. The quiz engine produces the score. The progress service uses the score. It does not ask the model whether to advance.

## Screens

1. Login and sign up. Signed-out pages show only Log in and Sign up.
2. Dashboard: active goals and past goals, next topic, Continue, and create a goal.
3. Goal setup with one field, What do you want to learn?, then the proposed plan.
4. Plan review: edit topics, drag to reorder, keyboard move, Confirm and start.
5. Study session: topic, timer, Stop, and Finish.
6. Quiz and result. A fail shows Requiz. A pass opens notes.
7. Notes for the current subtopic. Save, then the next topic or the dashboard.
8. Topics still left: drag to reorder, keyboard move, and split.
9. Outcome calendar, separate from the study session.
10. Progress share: copy the line or open the WhatsApp link.

## First APIs

- `POST /api/auth/register`
- `POST /api/auth/login`
- `POST /api/aims`
- `GET /api/aims`
- `POST /api/aims/{aimId}/plan`
- `POST /api/aims/{aimId}/plan/confirm`
- `GET /api/aims/{aimId}/today`
- `POST /api/aims/{aimId}/today/session/start`
- `POST /api/aims/{aimId}/today/session/stop`
- `POST /api/aims/{aimId}/today/session/finish`
- `GET /api/aims/{aimId}/today/quiz`
- `POST /api/aims/{aimId}/today/quiz`
- `POST /api/aims/{aimId}/today/quiz/retry`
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

Today’s session stays separate, for example Practice set, 20 minutes, pending. A missed day keeps the unfinished topic.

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

- A learner can finish one study loop from login to the next topic: create from a topic, confirm, time the session, pass the quiz, and save notes.
- The dashboard shows active goals and past goals.
- A failed quiz offers a new question set until the score is at least 60%.
- Notes stay closed until the quiz passes, and an empty note is rejected.
- The calendar shows the same outcomes and stays separate from the study session.
- Topics still left can be reordered or split, the unfinished topic stays first, and past days stay unchanged.
- The frontend never holds the AI key.
