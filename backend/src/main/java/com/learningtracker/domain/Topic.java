package com.learningtracker.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "topics")
public class Topic {

	@Id
	private UUID id;

	@Column(nullable = false)
	private UUID planId;

	@Column(nullable = false)
	private int sortOrder;

	@Column(nullable = false, length = 180)
	private String title;

	@Column(nullable = false)
	private int minutes;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20, columnDefinition = "varchar(20) default 'REMAINING'")
	private TopicStatus status;

	protected Topic() {
	}

	public Topic(UUID planId, int sortOrder, String title, int minutes) {
		this.id = UUID.randomUUID();
		this.planId = planId;
		this.sortOrder = sortOrder;
		this.title = title;
		this.minutes = minutes;
		this.status = TopicStatus.REMAINING;
	}

	public UUID getId() {
		return id;
	}

	public UUID getPlanId() {
		return planId;
	}

	public int getSortOrder() {
		return sortOrder;
	}

	public String getTitle() {
		return title;
	}

	public int getMinutes() {
		return minutes;
	}

	public TopicStatus getStatus() {
		return status == null ? TopicStatus.REMAINING : status;
	}

	public void replace(int sortOrder, String title, int minutes) {
		this.sortOrder = sortOrder;
		this.title = title;
		this.minutes = minutes;
	}

	public void advance() {
		this.status = TopicStatus.ADVANCED;
	}
}
