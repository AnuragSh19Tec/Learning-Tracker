package com.learningtracker.api;

import java.util.UUID;

public record TopicResponse(UUID id, int order, String title, int minutes, String status) {
}
