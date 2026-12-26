package com.learningtracker.api;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record QuizSubmitRequest(@NotEmpty List<@Valid QuizAnswerRequest> answers) {
}
