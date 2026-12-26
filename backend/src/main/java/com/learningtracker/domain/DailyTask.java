package com.learningtracker.domain;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private TaskStatus status;

	@Column(nullable = false)
	private boolean repeatDay;

	@Column
	private Integer elapsedSeconds;

	@Enumerated(EnumType.STRING)
	@Column(length = 20)
	private SessionStatus sessionStatus;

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
		this.status = TaskStatus.PENDING;
		this.repeatDay = repeatDay;
		this.elapsedSeconds = 0;
		this.sessionStatus = SessionStatus.IDLE;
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

	public TaskStatus getStatus() {
		return status;
	}

	public boolean isPending() {
		return status == TaskStatus.PENDING;
	}

	public boolean isRepeatDay() {
		return repeatDay;
	}

	public int currentElapsedSeconds() {
		int stored = elapsedSeconds == null ? 0 : elapsedSeconds;
		if (getSessionStatus() == SessionStatus.RUNNING && sessionStartedAt != null) {
			stored += (int) Math.max(0, Duration.between(sessionStartedAt, Instant.now()).getSeconds());
		}
		return stored;
	}

	public SessionStatus getSessionStatus() {
		return sessionStatus == null ? SessionStatus.IDLE : sessionStatus;
	}

	public boolean isSessionFinished() {
		return getSessionStatus() == SessionStatus.FINISHED;
	}

	public void startSession() {
		if (isSessionFinished() || getSessionStatus() == SessionStatus.RUNNING) {
			return;
		}
		sessionStatus = SessionStatus.RUNNING;
		sessionStartedAt = Instant.now();
		if (elapsedSeconds == null) {
			elapsedSeconds = 0;
		}
	}

	public void stopSession() {
		captureElapsed();
		if (!isSessionFinished()) {
			sessionStatus = SessionStatus.PAUSED;
		}
	}

	public void finishSession() {
		captureElapsed();
		sessionStatus = SessionStatus.FINISHED;
	}

	public void complete() {
		this.status = TaskStatus.DONE;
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
