# Learning Tracker guide

This guide is for someone opening the repo for the first time. It covers how to start the app, then how a learner uses it.

For pictures of the same flow, see [FLOWCHARTS.md](FLOWCHARTS.md). For stack and ports, see [TECHNICAL.md](TECHNICAL.md).

## What you need

- Java 21
- Node.js and npm
- MySQL running on `127.0.0.1:3306`
- PowerShell on Windows. The same commands work in other shells if you use `./mvnw` instead of `.\mvnw.cmd`.

## 1. Create the database

```sql
CREATE DATABASE IF NOT EXISTS learning_tracker;
```

Hibernate creates and updates the tables when the backend starts.

## 2. Set local backend properties

Copy the example file:

`backend/src/main/resources/application-local.properties.example`

to

`backend/src/main/resources/application-local.properties`

Set at least:

```properties
spring.datasource.password=your-mysql-password
app.jwt.secret=replace-with-a-secret-at-least-32-characters
```

The backend connects as `root`. That file stays on your machine and is not committed.

### AI provider

The default provider is `local`. The app still drafts a plan, writes a quiz, and reviews notes without a key.

To use Gemini, add:

```properties
app.ai.provider=gemini
app.ai.gemini.api-key=your-gemini-key
app.ai.gemini.model=gemini-3.6-flash
```

If Gemini is unavailable, Spring Boot falls back to the local adapter. React never receives the key.

Python is optional. Start `python-ai/app.py` on port 8090, then set `app.ai.provider=python`.

## 3. Start the backend

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Wait until the log says the app started. Then open:

`http://localhost:8081/api/health`

You should see `UP`.

## 4. Start the frontend

In a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

The Vite server proxies `/api` to Spring Boot on port 8081.

## 5. Use the app

### Sign in

1. Open Sign up and create an account.
2. Log in.
3. You land on the dashboard.

Signed-out pages show only Log in and Sign up.

### Create a goal

1. Click **Create a goal**.
2. Type what you want to learn, for example `Learn DSA`.
3. Click **Propose plan**.
4. The backend drafts topics. You can edit titles and minutes, drag to reorder or use the drag handle with the arrow keys, add, or remove.
5. Click **Confirm and start**.

The first topic becomes the first study session. You can keep more than one goal active.

### Study one topic

1. On the dashboard, click **Continue** for that goal.
2. The timer starts. Use **Stop** to pause, **Resume** to continue, and **Finish** when you are ready.
3. The quiz opens only after Finish.
4. Answer 3 to 5 questions. You can flag a question to leave it out of the score.
5. A score of 60% or higher is a pass.
6. Below 60%, click **Requiz**. You get a new question set. Repeat until you pass.
7. After a pass, write notes for that topic. Empty notes are rejected.
8. Save notes. The app opens the next topic, or the dashboard if the plan is finished.

### Other screens

- **Plan**: view the topic list. After start, the confirmed plan is read-only.
- **Topics still left**: drag remaining topics, or focus a drag handle and use the arrow keys. The unfinished topic stays first. You can split a remaining topic.
- **Calendar**: past days show advanced, repeated, or missed.
- **Notes history**: copy the progress line or open the WhatsApp share link.
- **Archive**: moves a goal to Past goals. A past goal stays readable. Study and plan edits stay closed.

## 6. Stop the app

Stop the frontend and backend terminals with Ctrl+C.

## Common problems

| What you see | What to check |
|---|---|
| Backend will not start | MySQL is running, the database exists, and `application-local.properties` has the right password |
| Frontend loads but API calls fail | Backend is running on port 8081 |
| Health check fails | Backend did not start. Read the backend terminal |
| Quiz stays locked | Finish the study session first |
| Notes page will not open | Pass the quiz first |
| Plan draft looks generic | Gemini may have fallen back to the local adapter. Check the backend log |

## Tests

Backend tests use the same MySQL database and the local AI adapter:

```powershell
cd backend
.\mvnw.cmd test
```

Python tests:

```powershell
cd python-ai
python test_app.py
```
