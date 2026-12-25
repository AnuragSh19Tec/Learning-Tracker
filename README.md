# Learning Tracker

A personal study tracker. A learner keeps active and past goals, creates a goal from a topic, edits the drafted plan, studies with a timer, takes a quiz, requizzes until 60%, writes notes, then moves to the next topic.

The browser talks only to Spring Boot. Quiz scoring, the advance decision, and stored history stay in the backend. The AI key never goes to React.

## Start here

| Doc | What it is for |
|---|---|
| [Guide](docs/GUIDE.md) | How to start the app and how a learner uses it |
| [Flowcharts](docs/FLOWCHARTS.md) | How the application works, step by step |
| [Technical notes](docs/TECHNICAL.md) | Stack, ports, architecture, and rules |
| [API](docs/API.md) | Endpoint list |
| [Plan](docs/PLAN.md) | Product rules |
| [Roadmap](docs/ROADMAP.md) | Checkpoint history |

## Quick start

Need Java 21, Node.js, and MySQL on `127.0.0.1:3306`.

1. Create the database:

```sql
CREATE DATABASE IF NOT EXISTS learning_tracker;
```

2. Copy `backend/src/main/resources/application-local.properties.example` to `application-local.properties` and set the MySQL password.

3. Start the backend:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

4. Start the frontend in a second terminal:

```powershell
cd frontend
npm install
npm run dev
```

5. Open `http://localhost:5173`. Sign up, create a goal such as `Learn DSA`, confirm the plan, then study.

Health check: `http://localhost:8081/api/health`.

The full start guide, including optional Gemini and Python, is in [docs/GUIDE.md](docs/GUIDE.md).
