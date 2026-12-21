package com.learningtracker.api;

import java.util.List;

public record MissedQuestionResponse(String prompt, List<String> options) {
}
