package com.learningtracker.api;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record QuizAnswerRequest(
		@NotNull UUID questionId,
		@Min(0) @Max(3) Integer selectedIndex,
		boolean flagged) {
}
