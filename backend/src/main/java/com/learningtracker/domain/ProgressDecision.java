package com.learningtracker.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "progress_decisions")
public class ProgressDecision {

	@Id
	private UUID id;

	@Column(nullable = false)
	private UUID aimId;

	@Column(nullable = false, unique = true)
	private UUID dailyTaskId;

	@Column(nullable = false, length = 20)
	private String decision;

	@Column(nullable = false)
	private Instant createdAt;

	protected ProgressDecision() {
	}

	public ProgressDecision(UUID aimId, UUID dailyTaskId, String decision) {
		this.id = UUID.randomUUID();
		this.aimId = aimId;
		this.dailyTaskId = dailyTaskId;
		this.decision = decision;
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

	public String getDecision() {
		return decision;
	}
}
