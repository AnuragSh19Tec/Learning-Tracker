package com.learningtracker.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "attempts")
public class Attempt {

	@Id
	private UUID id;

	@Column(nullable = false)
	private UUID dailyTaskId;

	@Column(nullable = false)
	private int scorePercent;

	@Column(nullable = false)
	private boolean passed;

	@Column(nullable = false)
	private int validQuestionCount;

	@Column(nullable = false, columnDefinition = "TEXT")
	private String answersJson;

	@Column(nullable = false)
	private Instant submittedAt;

	protected Attempt() {
	}

	public Attempt(UUID dailyTaskId, int scorePercent, boolean passed, int validQuestionCount, String answersJson) {
		this.id = UUID.randomUUID();
		this.dailyTaskId = dailyTaskId;
		this.scorePercent = scorePercent;
		this.passed = passed;
		this.validQuestionCount = validQuestionCount;
		this.answersJson = answersJson;
	}

	@PrePersist
	void onCreate() {
		if (submittedAt == null) {
			submittedAt = Instant.now();
		}
	}

	public UUID getId() {
		return id;
	}

	public UUID getDailyTaskId() {
		return dailyTaskId;
	}

	public int getScorePercent() {
		return scorePercent;
	}

	public boolean isPassed() {
		return passed;
	}

	public int getValidQuestionCount() {
		return validQuestionCount;
	}

	public String getAnswersJson() {
		return answersJson;
	}

	public Instant getSubmittedAt() {
		return submittedAt;
	}
}
