package com.learningtracker.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.service.GeneratedQuestion;
import com.learningtracker.service.GeneratedTopic;
import com.learningtracker.service.NoteReview;
import com.sun.net.httpserver.HttpServer;

class PythonAIServiceTest {

	private HttpServer server;
	private PythonAIService pythonAIService;

	@BeforeEach
	void startServer() throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/health", exchange -> write(exchange, "{\"status\":\"UP\"}"));
		server.createContext("/plan", exchange -> write(exchange, """
				{"source":"python","topics":[{"title":"Inner join","minutes":20},{"title":"Left join","minutes":20}]}
				"""));
		server.createContext("/quiz", exchange -> write(exchange, """
				{"source":"python","questions":[
				  {"prompt":"Q1","options":["a","b","c","d"],"correctIndex":0,"reason":"A"},
				  {"prompt":"Q2","options":["a","b","c","d"],"correctIndex":1,"reason":"B"},
				  {"prompt":"Q3","options":["a","b","c","d"],"correctIndex":2,"reason":"C"}
				]}
				"""));
		server.createContext("/note", exchange -> write(exchange, """
				{"source":"python","result":"CLEAR","sentence":"An inner join keeps matching rows."}
				"""));
		server.start();
		pythonAIService = new PythonAIService(
				new AiHttpClient(),
				new AiJson(),
				"http://127.0.0.1:" + server.getAddress().getPort());
	}

	@AfterEach
	void stopServer() {
		server.stop(0);
	}

	@Test
	void springCallsPythonForPlanQuizAndNote() {
		assertTrue(pythonAIService.available());
		assertEquals("python", pythonAIService.provider());

		Aim aim = new Aim(UUID.randomUUID(), "Learn SQL joins", LocalDate.now().plusDays(14), 20);
		List<GeneratedTopic> topics = pythonAIService.generatePlan(aim);
		assertEquals("Inner join", topics.get(0).title());

		DailyTask task = new DailyTask(aim.getId(), UUID.randomUUID(), LocalDate.now(), "Inner join", "Study Inner join", 20);
		List<GeneratedQuestion> questions = pythonAIService.generateQuiz(aim, task);
		assertEquals(3, questions.size());
		assertEquals(4, questions.get(0).options().size());

		NoteReview review = pythonAIService.reviewNote(
				"An inner join keeps only the rows that match in both tables. I checked the ON clause with customer and order ids and saw unmatched rows drop out of the result.");
		assertEquals("CLEAR", review.result());
		assertEquals("An inner join keeps matching rows.", review.sentence());
	}

	private void write(com.sun.net.httpserver.HttpExchange exchange, String body) throws IOException {
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		exchange.getResponseHeaders().add("Content-Type", "application/json");
		exchange.sendResponseHeaders(200, bytes.length);
		try (OutputStream output = exchange.getResponseBody()) {
			output.write(bytes);
		}
	}
}
