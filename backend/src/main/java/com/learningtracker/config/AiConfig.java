package com.learningtracker.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.learningtracker.ai.FallbackAIService;
import com.learningtracker.ai.GeminiAIService;
import com.learningtracker.ai.GroqAIService;
import com.learningtracker.ai.IAIService;
import com.learningtracker.ai.LocalAIService;
import com.learningtracker.ai.OpenAIAIService;

@Configuration
public class AiConfig {

	private static final Logger log = LoggerFactory.getLogger(AiConfig.class);

	@Bean
	@Primary
	IAIService aiService(
			@Value("${app.ai.provider:local}") String provider,
			LocalAIService localAIService,
			GeminiAIService geminiAIService,
			GroqAIService groqAIService,
			OpenAIAIService openAIAIService) {
		String selected = provider == null ? "local" : provider.trim().toLowerCase();
		IAIService chosen = switch (selected) {
			case "gemini" -> geminiAIService.hasKey() ? geminiAIService : missing("gemini", localAIService);
			case "groq" -> groqAIService.hasKey() ? groqAIService : missing("groq", localAIService);
			case "openai" -> openAIAIService.hasKey() ? openAIAIService : missing("openai", localAIService);
			default -> localAIService;
		};
		IAIService service = chosen == localAIService ? localAIService : new FallbackAIService(chosen, localAIService);
		log.info("AI provider: {}", service.provider());
		return service;
	}

	private IAIService missing(String provider, LocalAIService localAIService) {
		log.warn("AI provider {} has no API key. Using the local adapter.", provider);
		return localAIService;
	}
}
