package com.learningtracker.api;

public record ProgressShareResponse(
		String topic,
		int scorePercent,
		String noteSentence,
		String progressLine,
		String whatsappUrl) {
}
