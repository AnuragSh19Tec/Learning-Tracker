package com.learningtracker.api;

import java.util.UUID;

public record QuestionResultResponse(
		UUID questionId,
		String prompt,
		Integer selectedIndex,
		int correctIndex,
		String correctOption,
		String reason,
		boolean flagged,
		boolean correct) {
}
