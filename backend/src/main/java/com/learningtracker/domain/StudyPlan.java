package com.learningtracker.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "study_plans")
public class StudyPlan {

	@Id
	private UUID id;

	@Column(nullable = false, unique = true)
	private UUID aimId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PlanStatus status;

	@Column(length = 2000)
	private String overflowTitles;

	protected StudyPlan() {
	}

	public StudyPlan(UUID aimId) {
		this.id = UUID.randomUUID();
		this.aimId = aimId;
		this.status = PlanStatus.DRAFT;
	}

	public UUID getId() {
		return id;
	}

	public UUID getAimId() {
		return aimId;
	}

	public PlanStatus getStatus() {
		return status;
	}

	public void confirm() {
		this.status = PlanStatus.CONFIRMED;
		this.overflowTitles = null;
	}

	public String getOverflowTitles() {
		return overflowTitles;
	}

	public void setOverflowTitles(String overflowTitles) {
		this.overflowTitles = overflowTitles;
	}
}
