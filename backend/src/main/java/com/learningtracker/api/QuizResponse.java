package com.learningtracker.api;

import java.util.List;

public record QuizResponse(boolean submitted, List<QuizQuestionResponse> questions, QuizResultResponse result) {
}
