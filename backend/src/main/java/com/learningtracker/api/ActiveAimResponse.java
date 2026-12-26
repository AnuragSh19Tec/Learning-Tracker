package com.learningtracker.api;

import java.time.LocalDate;
import java.util.UUID;

public record ActiveAimResponse(
		UUID aimId,
		String title,
		LocalDate endDate,
		int dailyMinutes,
		String status,
		String planStatus,
		TodayTaskResponse today) {
}
