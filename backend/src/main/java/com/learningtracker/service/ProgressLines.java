package com.learningtracker.service;

public final class ProgressLines {

	private ProgressLines() {
	}

	public static String of(String topic, int scorePercent, String sentence) {
		return topic + ", " + scorePercent + "%, " + sentence;
	}
}
