"""Local Python AI service for Learning Tracker.

Spring Boot calls this service through IAIService. Scoring and the
advance-or-repeat decision stay in Spring Boot.
"""

from __future__ import annotations

import json
import sys
from datetime import date, datetime
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlparse

HOST = "127.0.0.1"
PORT = 8090


def question(prompt, a, b, c, d, correct_index, reason):
    return {
        "prompt": prompt,
        "options": [a, b, c, d],
        "correctIndex": correct_index,
        "reason": reason,
    }


QUIZ_BANK = {
    "inner join": [
        question("What does an inner join keep?", "Only rows that match in both tables", "Every row from the left table", "Every row from the right table", "Every row from both tables", 0, "An inner join returns only matching rows."),
        question("Which clause names the match columns?", "ON", "ORDER BY", "LIMIT", "DISTINCT", 0, "The ON clause states how the tables match."),
        question("If a left row has no match, an inner join...", "drops that row", "keeps it with nulls", "duplicates it", "stops the query", 0, "Unmatched rows are left out of an inner join."),
        question("Inner join is the right choice when you want...", "only related rows from both tables", "all left rows even without a match", "a sorted list of one table", "to delete unmatched rows", 0, "Use an inner join for rows that exist on both sides."),
    ],
    "practice set": [
        question("Which join keeps only matches?", "INNER JOIN", "LEFT JOIN", "RIGHT JOIN", "FULL JOIN", 0, "Inner join keeps matching rows only."),
        question("Which join keeps every left row?", "LEFT JOIN", "INNER JOIN", "RIGHT JOIN", "CROSS JOIN", 0, "Left join preserves the left table."),
        question("Unmatched columns are usually...", "NULL", "0", "FALSE", "the join key", 0, "Missing joined values appear as NULL."),
        question("The match condition belongs in...", "ON", "LIMIT", "DISTINCT", "OFFSET", 0, "ON names the columns that must match."),
    ],
}


def parse_date(value: str) -> date:
    return datetime.strptime(value, "%Y-%m-%d").date()


def study_days(today: date, end_date: date) -> int:
    if end_date <= today:
        return 1
    return max(1, (end_date - today).days + 1)


def outline(title: str, days: int) -> list[str]:
    subject = title.strip() or "Study goal"
    words = len(subject.split())
    count = max(1, min(days, min(6, max(2, words + 2))))
    if count == 1:
        return [subject]
    titles = [f"{subject}: foundations"]
    for index in range(2, count):
        titles.append(f"{subject}: practice {index - 1}")
    titles.append(f"{subject}: review")
    return titles


def plan_topics(payload: dict) -> dict:
    title = str(payload.get("title", "")).strip()
    daily_minutes = int(payload.get("dailyMinutes", 20))
    end_date = parse_date(str(payload.get("endDate")))
    today = parse_date(str(payload.get("today", date.today().isoformat())))
    days = study_days(today, end_date)
    titles = outline(title, days)[:days]
    return {
        "source": "python",
        "topics": [
            {"title": topic, "minutes": daily_minutes, "order": index + 1}
            for index, topic in enumerate(titles)
        ],
    }


def quiz_questions(payload: dict) -> dict:
    topic = str(payload.get("topic", "")).strip()
    known = QUIZ_BANK.get(topic.lower())
    if known:
        questions = known
    else:
        questions = [
            question(
                f"What should you be able to explain after studying {topic}?",
                "The main idea and one example",
                "Only the title of the topic",
                "A list of unrelated tools",
                "Nothing until the aim ends",
                0,
                "A clear study note names the idea and an example.",
            ),
            question(
                f"A useful practice step for {topic} is...",
                "Work one small example and check the result",
                "Skip practice and mark the day done",
                "Copy a heading without reading it",
                "Change the aim title",
                0,
                "One checked example shows whether the topic is understood.",
            ),
            question(
                f"If a question about {topic} is wrong, you should...",
                "Read the reason and keep the missed idea for review",
                "Ignore it and advance anyway",
                "Delete the topic",
                "Close the aim",
                0,
                "Missed questions stay with the unfinished topic.",
            ),
            question(
                f"The daily task for {topic} fits the aim when it...",
                "stays within the daily minutes",
                "takes the whole weekend",
                "has no topic name",
                "skips the quiz",
                0,
                "Each topic is sized to the daily minutes.",
            ),
        ]
    return {"source": "python", "questions": questions}


def review_note(payload: dict) -> dict:
    text = str(payload.get("text", "")).strip()
    if not text:
        return {"source": "python", "result": "VAGUE", "sentence": ""}
    words = text.split()
    normalized = "".join(ch.lower() if ch.isalpha() or ch.isspace() else " " for ch in text)
    normalized = " ".join(normalized.split())
    vague = len(words) < 20 or normalized in {"done", "revised", "i studied"}
    sentence = text.split(".", 1)[0].strip()
    if "." in text:
        sentence = sentence + "."
    if len(sentence) > 180:
        sentence = sentence[:177].strip() + "..."
    return {
        "source": "python",
        "result": "VAGUE" if vague else "CLEAR",
        "sentence": sentence,
        "wordCount": len(words),
    }


class Handler(BaseHTTPRequestHandler):
    def do_GET(self):
        if urlparse(self.path).path == "/health":
            self._send(200, {"service": "learning-tracker-python-ai", "status": "UP"})
            return
        self._send(404, {"message": "Not found"})

    def do_POST(self):
        path = urlparse(self.path).path
        payload = self._read_json()
        if path == "/plan":
            self._send(200, plan_topics(payload))
            return
        if path == "/quiz":
            self._send(200, quiz_questions(payload))
            return
        if path == "/note":
            self._send(200, review_note(payload))
            return
        self._send(404, {"message": "Not found"})

    def log_message(self, format, *args):
        print("[python-ai]", format % args, flush=True)

    def _read_json(self) -> dict:
        length = int(self.headers.get("Content-Length", "0"))
        raw = self.rfile.read(length) if length else b"{}"
        if not raw:
            return {}
        return json.loads(raw.decode("utf-8"))

    def _send(self, status: int, body: dict):
        data = json.dumps(body).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)


def main():
    server = ThreadingHTTPServer((HOST, PORT), Handler)
    print(f"Python AI service listening on http://{HOST}:{PORT}", flush=True)
    sys.stdout.flush()
    server.serve_forever()


if __name__ == "__main__":
    main()
