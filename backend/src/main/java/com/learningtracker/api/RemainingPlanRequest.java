package com.learningtracker.api;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;

public record RemainingPlanRequest(@NotEmpty List<UUID> topicIds) {
}
