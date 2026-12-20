package com.learningtracker.api;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

public record PlanRequest(@NotEmpty List<@Valid TopicRequest> topics) {
}
