package com.learningtracker.api;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record DashboardResponse(
		UUID aimId,
		String title,
		LocalDate endDate,
		int dailyMinutes,
		int daysLeft,
		String planStatus,
		List<StudyDayResponse> history,
		TodayTaskResponse today,
		Integer latestScore,
		String noteResult,
		int streak,
		String progressLine,
		String whatsappUrl) {
}
