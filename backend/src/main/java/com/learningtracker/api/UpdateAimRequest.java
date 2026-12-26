package com.learningtracker.api;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateAimRequest(
		@NotNull LocalDate endDate,
		@NotNull @Min(10) @Max(120) Integer dailyMinutes) {
}
