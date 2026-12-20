package com.learningtracker.domain;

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

	protected DailyTask() {
	}

	public DailyTask(UUID aimId, UUID topicId, LocalDate taskDate, String topicTitle, String taskText, int minutes) {
		this.id = UUID.randomUUID();
		this.aimId = aimId;
		this.topicId = topicId;
		this.taskDate = taskDate;
		this.topicTitle = topicTitle;
		this.taskText = taskText;
		this.minutes = minutes;
		this.status = "PENDING";
	}

	public UUID getId() {
		return id;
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
}
