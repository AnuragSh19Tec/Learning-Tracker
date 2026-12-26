package com.learningtracker.domain;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "missed_questions")
public class MissedQuestion {

	@Id
	private UUID id;

	@Column(nullable = false)
	private UUID aimId;

	@Column(nullable = false)
	private UUID topicId;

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

	protected MissedQuestion() {
	}

	public MissedQuestion(UUID aimId, UUID topicId, Question question) {
		this.id = UUID.randomUUID();
		this.aimId = aimId;
		this.topicId = topicId;
		this.prompt = question.getPrompt();
		List<String> options = question.options();
		this.option0 = options.get(0);
		this.option1 = options.get(1);
		this.option2 = options.get(2);
		this.option3 = options.get(3);
		this.correctIndex = question.getCorrectIndex();
		this.reason = question.getReason();
	}

	public UUID getTopicId() {
		return topicId;
	}

	public String getPrompt() {
		return prompt;
	}

	public List<String> options() {
		return List.of(option0, option1, option2, option3);
	}

	public int getCorrectIndex() {
		return correctIndex;
	}

	public String getReason() {
		return reason;
	}
}
