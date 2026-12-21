package com.learningtracker.service;

import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LocalNoteReviewer implements INoteReviewer {

	private static final Set<String> VAGUE_ONLY = Set.of("done", "revised", "i studied");

	@Override
	public NoteReview review(String text) {
		if (text == null || text.trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The learning note cannot be empty");
		}
		String trimmed = text.trim();
		String[] words = trimmed.split("\\s+");
		int wordCount = words.length;
		String normalized = trimmed.toLowerCase(Locale.ROOT).replaceAll("[^a-z\\s]", "").replaceAll("\\s+", " ").trim();
		boolean vague = wordCount < 20 || VAGUE_ONLY.contains(normalized);
		return new NoteReview(vague ? "VAGUE" : "CLEAR", wordCount, sentenceFrom(trimmed));
	}

	private String sentenceFrom(String text) {
		int end = text.indexOf('.');
		String sentence = end >= 0 ? text.substring(0, end + 1).trim() : text;
		if (sentence.length() > 180) {
			return sentence.substring(0, 177).trim() + "...";
		}
		return sentence;
	}
}
