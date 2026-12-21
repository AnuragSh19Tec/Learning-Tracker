package com.learningtracker.ai;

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
public class GeminiAIService implements IAIService {

	private final AiHttpClient httpClient;
	private final AiJson aiJson;
	private final String apiKey;
	private final String model;

	public GeminiAIService(
			AiHttpClient httpClient,
			AiJson aiJson,
			@Value("${app.ai.gemini.api-key:}") String apiKey,
			@Value("${app.ai.gemini.model:gemini-2.0-flash}") String model) {
		this.httpClient = httpClient;
		this.aiJson = aiJson;
		this.apiKey = apiKey;
		this.model = model;
	}

	@Override
	public String provider() {
		return "gemini";
	}

	@Override
	public List<GeneratedTopic> generatePlan(Aim aim) {
		return aiJson.topics(aiJson.parseModelJson(complete(AiPrompts.plan(aim))), aim);
	}

	@Override
	public List<GeneratedQuestion> generateQuiz(Aim aim, DailyTask task) {
		return aiJson.questions(aiJson.parseModelJson(complete(AiPrompts.quiz(aim, task))));
	}

	@Override
	public NoteReview reviewNote(String text) {
		int wordCount = text.trim().split("\\s+").length;
		return aiJson.note(aiJson.parseModelJson(complete(AiPrompts.note(text))), wordCount);
	}

	public boolean hasKey() {
		return apiKey != null && !apiKey.isBlank();
	}

	private String complete(String prompt) {
		if (!hasKey()) {
			throw new IllegalStateException("Gemini API key is missing");
		}
		String url = "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent";
		String body = aiJson.write(Map.of(
				"contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))),
				"generationConfig", Map.of("responseMimeType", "application/json")));
		return aiJson.geminiText(httpClient.postJson(url, "x-goog-api-key", apiKey, body));
	}
}
