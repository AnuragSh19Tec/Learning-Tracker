package com.learningtracker.api;

public record TodayTaskResponse(String topic, String task, int minutes, String status) {
}
