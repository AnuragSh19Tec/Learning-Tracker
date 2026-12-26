package com.learningtracker.api;

public record ProgressResponse(
		String topic,
		int scorePercent,
		boolean passed,
		String noteResult,
		String noteSentence,
		String decision,
		String progressLine,
		TodayTaskResponse nextTask) {
}
