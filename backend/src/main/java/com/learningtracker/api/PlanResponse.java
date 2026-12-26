package com.learningtracker.api;

import java.util.List;

public record PlanResponse(String status, List<TopicResponse> topics, List<String> overflow) {
}
