package com.learningtracker.domain;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "daily_tasks")
public class DailyTask {

	@Id
	private UUID id;

	@Column(nullable = false)
	private UUID aimId;

	@Column(nullable = false)
	private UUID topicId;

	@Column(nullable = false)
	private LocalDate taskDate;

	@Column(nullable = false, length = 180)
	private String topicTitle;

	@Column(nullable = false, length = 300)
	private String taskText;

	@Column(nullable = false)
	private int minutes;

	@Column(nullable = false, length = 20)
	private String status;

	@Column(nullable = false)
	private boolean repeatDay;

	@Column
	private Integer elapsedSeconds;

	@Column(length = 20)
	private String sessionStatus;

	@Column
	private Instant sessionStartedAt;

	protected DailyTask() {
	}

	public DailyTask(UUID aimId, UUID topicId, LocalDate taskDate, String topicTitle, String taskText, int minutes) {
		this(aimId, topicId, taskDate, topicTitle, taskText, minutes, false);
	}

	public DailyTask(
			UUID aimId,
			UUID topicId,
			LocalDate taskDate,
			String topicTitle,
			String taskText,
			int minutes,
			boolean repeatDay) {
		this.id = UUID.randomUUID();
		this.aimId = aimId;
		this.topicId = topicId;
		this.taskDate = taskDate;
		this.topicTitle = topicTitle;
		this.taskText = taskText;
		this.minutes = minutes;
		this.status = "PENDING";
		this.repeatDay = repeatDay;
		this.elapsedSeconds = 0;
		this.sessionStatus = "IDLE";
	}

	public UUID getId() {
		return id;
	}

	public UUID getAimId() {
		return aimId;
	}

	public UUID getTopicId() {
		return topicId;
	}

	public LocalDate getTaskDate() {
		return taskDate;
	}

	public String getTopicTitle() {
		return topicTitle;
	}

	public String getTaskText() {
		return taskText;
	}

	public int getMinutes() {
		return minutes;
	}

	public String getStatus() {
		return status;
	}

	public boolean isRepeatDay() {
		return repeatDay;
	}

	public int currentElapsedSeconds() {
		int stored = elapsedSeconds == null ? 0 : elapsedSeconds;
		if ("RUNNING".equals(getSessionStatus()) && sessionStartedAt != null) {
			stored += (int) Math.max(0, Duration.between(sessionStartedAt, Instant.now()).getSeconds());
		}
		return stored;
	}

	public String getSessionStatus() {
		return sessionStatus == null || sessionStatus.isBlank() ? "IDLE" : sessionStatus;
	}

	public boolean isSessionFinished() {
		return "FINISHED".equals(getSessionStatus());
	}

	public void startSession() {
		if (isSessionFinished()) {
			return;
		}
		if ("RUNNING".equals(getSessionStatus())) {
			return;
		}
		sessionStatus = "RUNNING";
		sessionStartedAt = Instant.now();
		if (elapsedSeconds == null) {
			elapsedSeconds = 0;
		}
	}

	public void stopSession() {
		captureElapsed();
		if (!isSessionFinished()) {
			sessionStatus = "PAUSED";
		}
	}

	public void finishSession() {
		captureElapsed();
		sessionStatus = "FINISHED";
	}

	public void complete() {
		this.status = "DONE";
	}

	public void moveTo(LocalDate taskDate) {
		this.taskDate = taskDate;
	}

	public void replaceTopic(UUID topicId, String topicTitle, String taskText, int minutes) {
		this.topicId = topicId;
		this.topicTitle = topicTitle;
		this.taskText = taskText;
		this.minutes = minutes;
	}

	private void captureElapsed() {
		elapsedSeconds = currentElapsedSeconds();
		sessionStartedAt = null;
	}
}
