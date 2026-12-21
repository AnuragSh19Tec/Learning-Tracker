package com.learningtracker.domain;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "study_days")
public class StudyDay {

	@Id
	private UUID id;

	@Column(nullable = false)
	private UUID aimId;

	@Column(nullable = false)
	private LocalDate studyDate;

	@Column(nullable = false, length = 180)
	private String topicTitle;

	@Column(nullable = false, length = 20)
	private String outcome;

	protected StudyDay() {
	}

	public StudyDay(UUID aimId, LocalDate studyDate, String topicTitle, String outcome) {
		this.id = UUID.randomUUID();
		this.aimId = aimId;
		this.studyDate = studyDate;
		this.topicTitle = topicTitle;
		this.outcome = outcome;
	}

	public UUID getAimId() {
		return aimId;
	}

	public LocalDate getStudyDate() {
		return studyDate;
	}

	public String getTopicTitle() {
		return topicTitle;
	}

	public String getOutcome() {
		return outcome;
	}
}
