package com.learningtracker.api;

public record NoteResponse(
		String result,
		int wordCount,
		String sentence,
		String decision,
		TodayTaskResponse nextTask) {
}
