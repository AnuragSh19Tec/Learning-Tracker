package com.learningtracker.service;

import java.util.List;

public record GeneratedQuestion(String prompt, List<String> options, int correctIndex, String reason) {
}
