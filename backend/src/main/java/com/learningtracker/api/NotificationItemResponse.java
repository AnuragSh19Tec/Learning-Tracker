package com.learningtracker.api;

import java.time.Instant;

public record NotificationItemResponse(String channel, String type, String text, Instant createdAt) {
}
