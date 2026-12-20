package com.learningtracker.api;

public record HealthResponse(String service, String status, String checkpoint) {
}
