package com.learningtracker.api;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record TodayStudyResponse(
		UUID taskId,
		String topic,
		String task,
		int minutes,
		String status,
		LocalDate taskDate,
		boolean repeatDay,
		boolean quizSubmitted,
		boolean quizPassed,
		boolean noteSubmitted,
		String sessionStatus,
		int elapsedSeconds,
		String decision,
		TodayTaskResponse nextTask,
		List<MissedQuestionResponse> missedQuestions) {
}
