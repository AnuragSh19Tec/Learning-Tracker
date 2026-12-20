package com.learningtracker.api;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TopicRequest(
		@NotNull @Min(1) Integer order,
		@NotBlank @Size(max = 180) String title,
		@NotNull @Min(10) Integer minutes) {
}
