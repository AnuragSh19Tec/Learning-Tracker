package com.learningtracker.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "aims")
public class Aim {

	@Id
	private UUID id;

	@Column(nullable = false)
	private UUID userId;

	@Column(nullable = false, length = 180)
	private String title;

	@Column(nullable = false)
	private LocalDate endDate;

	@Column(nullable = false)
	private int dailyMinutes;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private AimStatus status;

	@Column(nullable = false)
	private Instant createdAt;

	protected Aim() {
	}

	public Aim(UUID userId, String title, LocalDate endDate, int dailyMinutes) {
		this.id = UUID.randomUUID();
		this.userId = userId;
		this.title = title;
		this.endDate = endDate;
		this.dailyMinutes = dailyMinutes;
		this.status = AimStatus.ACTIVE;
	}

	@PrePersist
	void onCreate() {
		if (createdAt == null) {
			createdAt = Instant.now();
		}
	}

	public UUID getId() {
		return id;
	}

	public UUID getUserId() {
		return userId;
	}

	public String getTitle() {
		return title;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public int getDailyMinutes() {
		return dailyMinutes;
	}

	public AimStatus getStatus() {
		return status;
	}

	public void update(LocalDate endDate, int dailyMinutes) {
		this.endDate = endDate;
		this.dailyMinutes = dailyMinutes;
	}

	public void archive() {
		this.status = AimStatus.ARCHIVED;
	}
}
