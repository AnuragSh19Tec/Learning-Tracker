import json
import threading
import unittest
from http.client import HTTPConnection
from http.server import ThreadingHTTPServer

from app import HOST, Handler, plan_topics, quiz_questions, review_note


class PythonAiServiceTest(unittest.TestCase):
    def test_plan_quiz_and_note_follow_the_same_shapes(self):
        plan = plan_topics({
            "title": "Learn SQL joins",
            "endDate": "2027-01-04",
            "dailyMinutes": 20,
            "today": "2026-12-21",
        })
        self.assertIn("Learn SQL joins", plan["topics"][0]["title"])
        self.assertGreaterEqual(len(plan["topics"]), 1)
        self.assertNotEqual("Inner join", plan["topics"][0]["title"])
        self.assertNotEqual("Core ideas", plan["topics"][1]["title"] if len(plan["topics"]) > 1 else "")

        quiz = quiz_questions({"topic": "Inner join", "task": "Study Inner join"})
        self.assertEqual(4, len(quiz["questions"]))
        self.assertEqual(4, len(quiz["questions"][0]["options"]))

        review = review_note({
            "text": "An inner join keeps only the rows that match in both tables. I checked the ON clause with customer and order ids and saw unmatched rows drop out of the result."
        })
        self.assertEqual("CLEAR", review["result"])
        self.assertTrue(review["sentence"])

    def test_health_endpoint_is_up(self):
        server = ThreadingHTTPServer((HOST, 0), Handler)
        thread = threading.Thread(target=server.serve_forever, daemon=True)
        thread.start()
        try:
            connection = HTTPConnection(HOST, server.server_address[1], timeout=5)
            connection.request("GET", "/health")
            response = connection.getresponse()
            body = json.loads(response.read().decode("utf-8"))
            self.assertEqual(200, response.status)
            self.assertEqual("UP", body["status"])
        finally:
            server.shutdown()
            server.server_close()


if __name__ == "__main__":
    unittest.main()
