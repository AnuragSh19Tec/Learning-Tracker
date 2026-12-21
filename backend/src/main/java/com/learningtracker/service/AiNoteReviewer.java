package com.learningtracker.service;

import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.learningtracker.ai.IAIService;

@Service
@Primary
public class AiNoteReviewer implements INoteReviewer {

	private final LocalNoteReviewer localNoteReviewer;
	private final IAIService aiService;

	public AiNoteReviewer(LocalNoteReviewer localNoteReviewer, IAIService aiService) {
		this.localNoteReviewer = localNoteReviewer;
		this.aiService = aiService;
	}

	@Override
	public NoteReview review(String text) {
		if (text == null || text.trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The learning note cannot be empty");
		}
		NoteReview local = localNoteReviewer.review(text);
		if ("VAGUE".equals(local.result()) || "local".equals(aiService.provider())) {
			return local;
		}
		NoteReview ai = aiService.reviewNote(text);
		if ("VAGUE".equals(local.result())) {
			return local;
		}
		return new NoteReview(ai.result(), local.wordCount(), ai.sentence());
	}
}
