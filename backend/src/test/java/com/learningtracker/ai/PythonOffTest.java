package com.learningtracker.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
		"app.ai.provider=python",
		"app.ai.python.base-url=http://127.0.0.1:1"
})
class PythonOffTest {

	@Autowired
	private IAIService aiService;

	@Test
	void turningPythonOffKeepsTheLocalAdapter() {
		assertEquals("local", aiService.provider());
	}
}
