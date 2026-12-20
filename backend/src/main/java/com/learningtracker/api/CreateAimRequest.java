package com.learningtracker.api;

import java.time.LocalDate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateAimRequest(
		@NotBlank @Size(max = 180) String title,
		@NotNull LocalDate endDate,
		@NotNull @Min(10) @Max(120) Integer dailyMinutes) {
}
