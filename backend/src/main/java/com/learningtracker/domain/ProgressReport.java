package com.learningtracker.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "progress_reports")
public class ProgressReport {

	@Id
	private UUID id;

	@Column(nullable = false)
	private UUID aimId;

	@Column(nullable = false, unique = true)
	private UUID dailyTaskId;

	@Column(nullable = false, length = 180)
	private String topicTitle;

	@Column(nullable = false)
	private int scorePercent;

	@Column(nullable = false, length = 300)
	private String noteSentence;

	@Column(nullable = false, length = 500)
	private String progressLine;

	@Column(nullable = false)
	private Instant createdAt;

	protected ProgressReport() {
	}

	public ProgressReport(UUID aimId, UUID dailyTaskId, String topicTitle, int scorePercent, String noteSentence, String progressLine) {
		this.id = UUID.randomUUID();
		this.aimId = aimId;
		this.dailyTaskId = dailyTaskId;
		this.topicTitle = topicTitle;
		this.scorePercent = scorePercent;
		this.noteSentence = noteSentence;
		this.progressLine = progressLine;
	}

	@PrePersist
	void onCreate() {
		if (createdAt == null) {
			createdAt = Instant.now();
		}
	}

	public UUID getAimId() {
		return aimId;
	}

	public UUID getDailyTaskId() {
		return dailyTaskId;
	}

	public String getTopicTitle() {
		return topicTitle;
	}

	public int getScorePercent() {
		return scorePercent;
	}

	public String getNoteSentence() {
		return noteSentence;
	}

	public String getProgressLine() {
		return progressLine;
	}
}
