package com.learningtracker.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class OpenAIAIService extends ChatCompletionsAIService {

	public OpenAIAIService(
			AiHttpClient httpClient,
			AiJson aiJson,
			@Value("${app.ai.openai.api-key:}") String apiKey,
			@Value("${app.ai.openai.model:gpt-4o-mini}") String model) {
		super(httpClient, aiJson, "openai", "https://api.openai.com/v1/chat/completions", apiKey, model);
	}
}
