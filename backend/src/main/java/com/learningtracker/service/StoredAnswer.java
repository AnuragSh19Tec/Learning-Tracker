package com.learningtracker.service;

import java.util.UUID;

public record StoredAnswer(UUID questionId, Integer selectedIndex, boolean flagged, boolean correct) {
}
