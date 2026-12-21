package com.learningtracker.api;

import java.util.List;

public record QuizResultResponse(
		int scorePercent,
		boolean passed,
		int validQuestionCount,
		List<QuestionResultResponse> results) {
}
