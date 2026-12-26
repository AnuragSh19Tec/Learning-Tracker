package com.learningtracker.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "learning_notes")
public class LearningNote {

	@Id
	private UUID id;

	@Column(nullable = false, unique = true)
	private UUID dailyTaskId;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String text;

	@Column(nullable = false)
	private int wordCount;

	@Column(nullable = false, length = 20)
	private String result;

	@Column(nullable = false, length = 300)
	private String sentence;

	@Column(nullable = false)
	private Instant createdAt;

	protected LearningNote() {
	}

	public LearningNote(UUID dailyTaskId, String text, int wordCount, String result, String sentence) {
		this.id = UUID.randomUUID();
		this.dailyTaskId = dailyTaskId;
		this.text = text;
		this.wordCount = wordCount;
		this.result = result;
		this.sentence = sentence;
	}

	@PrePersist
	void onCreate() {
		if (createdAt == null) {
			createdAt = Instant.now();
		}
	}

	public UUID getDailyTaskId() {
		return dailyTaskId;
	}

	public String getText() {
		return text;
	}

	public int getWordCount() {
		return wordCount;
	}

	public String getResult() {
		return result;
	}

	public String getSentence() {
		return sentence;
	}
}
