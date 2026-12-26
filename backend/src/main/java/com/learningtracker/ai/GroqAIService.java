package com.learningtracker.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GroqAIService extends ChatCompletionsAIService {

	public GroqAIService(
			AiHttpClient httpClient,
			AiJson aiJson,
			@Value("${app.ai.groq.api-key:}") String apiKey,
			@Value("${app.ai.groq.model:llama-3.3-70b-versatile}") String model) {
		super(httpClient, aiJson, "groq", "https://api.groq.com/openai/v1/chat/completions", apiKey, model);
	}
}
