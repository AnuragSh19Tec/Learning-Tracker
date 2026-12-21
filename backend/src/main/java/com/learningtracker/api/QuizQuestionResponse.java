package com.learningtracker.api;

import java.util.List;
import java.util.UUID;

public record QuizQuestionResponse(UUID id, int order, String prompt, List<String> options) {
}
