package com.learningtracker.ai;

import java.util.List;
import java.util.Map;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.service.GeneratedQuestion;
import com.learningtracker.service.GeneratedTopic;
import com.learningtracker.service.NoteReview;

public abstract class ChatCompletionsAIService implements IAIService {

	private final AiHttpClient httpClient;
	private final AiJson aiJson;
	private final String provider;
	private final String url;
	private final String apiKey;
	private final String model;

	protected ChatCompletionsAIService(
			AiHttpClient httpClient,
			AiJson aiJson,
			String provider,
			String url,
			String apiKey,
			String model) {
		this.httpClient = httpClient;
		this.aiJson = aiJson;
		this.provider = provider;
		this.url = url;
		this.apiKey = apiKey;
		this.model = model;
	}

	@Override
	public String provider() {
		return provider;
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
			throw new IllegalStateException(provider + " API key is missing");
		}
		String body = aiJson.write(Map.of(
				"model", model,
				"messages", List.of(Map.of("role", "user", "content", prompt)),
				"response_format", Map.of("type", "json_object")));
		return aiJson.chatText(httpClient.postJson(url, "Authorization", "Bearer " + apiKey, body));
	}
}
