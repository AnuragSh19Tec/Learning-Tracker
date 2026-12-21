package com.learningtracker.domain;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "questions")
public class Question {

	@Id
	private UUID id;

	@Column(nullable = false)
	private UUID dailyTaskId;

	@Column(nullable = false)
	private int sortOrder;

	@Column(nullable = false, length = 400)
	private String prompt;

	@Column(nullable = false, length = 240)
	private String option0;

	@Column(nullable = false, length = 240)
	private String option1;

	@Column(nullable = false, length = 240)
	private String option2;

	@Column(nullable = false, length = 240)
	private String option3;

	@Column(nullable = false)
	private int correctIndex;

	@Column(nullable = false, length = 300)
	private String reason;

	protected Question() {
	}

	public Question(
			UUID dailyTaskId,
			int sortOrder,
			String prompt,
			List<String> options,
			int correctIndex,
			String reason) {
		this.id = UUID.randomUUID();
		this.dailyTaskId = dailyTaskId;
		this.sortOrder = sortOrder;
		this.prompt = prompt;
		this.option0 = options.get(0);
		this.option1 = options.get(1);
		this.option2 = options.get(2);
		this.option3 = options.get(3);
		this.correctIndex = correctIndex;
		this.reason = reason;
	}

	public UUID getId() {
		return id;
	}

	public UUID getDailyTaskId() {
		return dailyTaskId;
	}

	public int getSortOrder() {
		return sortOrder;
	}

	public String getPrompt() {
		return prompt;
	}

	public List<String> options() {
		return List.of(option0, option1, option2, option3);
	}

	public String optionAt(int index) {
		return options().get(index);
	}

	public int getCorrectIndex() {
		return correctIndex;
	}

	public String getReason() {
		return reason;
	}
}
