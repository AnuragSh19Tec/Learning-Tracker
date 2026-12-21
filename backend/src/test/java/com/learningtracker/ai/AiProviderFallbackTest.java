package com.learningtracker.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = "app.ai.provider=groq")
class AiProviderFallbackTest {

	@Autowired
	private IAIService aiService;

	@Test
	void missingGroqKeyKeepsTheLocalAdapter() {
		assertEquals("local", aiService.provider());
	}
}
