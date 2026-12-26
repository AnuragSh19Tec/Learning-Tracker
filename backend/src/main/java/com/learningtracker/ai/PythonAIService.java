package com.learningtracker.ai;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.service.GeneratedQuestion;
import com.learningtracker.service.GeneratedTopic;
import com.learningtracker.service.NoteReview;

@Service
public class PythonAIService implements IAIService {

	private final AiHttpClient httpClient;
	private final AiJson aiJson;
	private final String baseUrl;
	private final HttpClient healthClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(2))
			.build();

	public PythonAIService(
			AiHttpClient httpClient,
			AiJson aiJson,
			@Value("${app.ai.python.base-url:http://127.0.0.1:8090}") String baseUrl) {
		this.httpClient = httpClient;
		this.aiJson = aiJson;
		this.baseUrl = trimSlash(baseUrl);
	}

	@Override
	public String provider() {
		return "python";
	}

	@Override
	public List<GeneratedTopic> generatePlan(Aim aim) {
		String body = aiJson.write(Map.of(
				"title", aim.getTitle(),
				"endDate", aim.getEndDate().toString(),
				"dailyMinutes", aim.getDailyMinutes(),
				"today", LocalDate.now().toString()));
		return aiJson.topics(aiJson.parseModelJson(post("/plan", body)), aim);
	}

	@Override
	public List<GeneratedQuestion> generateQuiz(Aim aim, DailyTask task) {
		String body = aiJson.write(Map.of(
				"aimTitle", aim.getTitle(),
				"topic", task.getTopicTitle(),
				"task", task.getTaskText()));
		return aiJson.questions(aiJson.parseModelJson(post("/quiz", body)));
	}

	@Override
	public NoteReview reviewNote(String text) {
		int wordCount = text.trim().split("\\s+").length;
		String body = aiJson.write(Map.of("text", text));
		return aiJson.note(aiJson.parseModelJson(post("/note", body)), wordCount);
	}

	public boolean available() {
		try {
			HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/health"))
					.timeout(Duration.ofSeconds(2))
					.GET()
					.build();
			HttpResponse<String> response = healthClient.send(request, HttpResponse.BodyHandlers.ofString());
			return response.statusCode() >= 200 && response.statusCode() < 300
					&& response.body() != null
					&& response.body().contains("UP");
		} catch (Exception exception) {
			return false;
		}
	}

	private String post(String path, String body) {
		return httpClient.postJson(baseUrl + path, null, null, body);
	}

	private static String trimSlash(String url) {
		if (url == null || url.isBlank()) {
			return "http://127.0.0.1:8090";
		}
		return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
	}
}
