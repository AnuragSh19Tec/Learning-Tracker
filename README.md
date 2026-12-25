# Learning Tracker

A personal study tracker. One learner can keep several active aims, follow a daily plan for each, take a short quiz, write what they understood, and get the next task from that evidence.

## Stack

| Part | Choice | When |
|---|---|---|
| Frontend | React, Vite, TypeScript | Built with each checkpoint, starting at Checkpoint 1 |
| Backend | Spring Boot | First |
| Database | Relational SQL | First |
| AI | Called from the backend | Checkpoint 7, behind `IAIService` |
| Python | Behind the same AI interface | Checkpoint 8 |

The browser talks only to Spring Boot. Scoring, the repeat-or-advance rule, and stored history stay in the backend.

## Documents

- [Roadmap and checkpoints](docs/ROADMAP.md)
- [Project plan](docs/PLAN.md)
- [Flowcharts](docs/FLOWCHARTS.md)
- [Frontend ideas](docs/FRONTEND-IDEAS.md)
- [API documentation](docs/API.md)

Current stop: Checkpoint 9, tests, API docs, and handoff. See the roadmap for the done criteria.

## MySQL

Create the database, then copy `backend/src/main/resources/application-local.properties.example` to `application-local.properties` and set the MySQL password.

```sql
CREATE DATABASE IF NOT EXISTS learning_tracker;
```

The backend connects as `root` on `127.0.0.1:3306`. AI keys stay in that local file or in environment-backed properties. The default provider is `local`. Set `app.ai.provider` to `gemini`, `groq`, `openai`, or `python` to change only the adapter.

## Run the app

Start the backend:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Optional Python AI service, on port 8090:

```powershell
cd python-ai
python app.py
```

Then set `app.ai.provider=python` in `application-local.properties`. If Python is off, Spring Boot keeps the local adapter and the study rules stay the same. React still calls only Spring Boot.

Start the frontend in a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Sign up or log in, create one or more aims or load the worked week, then use the dashboard history, today’s task, the calendar, the topics still left, and the progress line. Console reminders print in the backend log and do not need an email account. Plan, quiz, and note review stay on the same screens and call Spring Boot. The browser never holds an AI key.

Health check: `http://localhost:8081/api/health`.

The backend uses port 8081 because port 8080 is already in use on this machine.

## Tests

Backend tests use the same MySQL database:

```powershell
cd backend
.\mvnw.cmd test
```

Python tests:

```powershell
cd python-ai
python test_app.py
```

The worked week is the acceptance check. After login, load Learn SQL joins and confirm day 1 Inner join advanced, day 3 Right join repeated, day 4 Right join missed, day 5 Right join advanced, then Practice set on today’s card. Calendar, remaining-topic edits, a repeat-day quiz, the note, and the progress line should match Checkpoint 5 and Checkpoint 6.

## Specification

The product rules are in the Learning Tracker System specification, with this app now allowing several active aims: a daily task per aim, a quiz of 3 to 5 questions, a learning note, dashboard history, an outcome calendar, missed questions on a repeat day, edits to the topics still left, and a shareable progress line.
