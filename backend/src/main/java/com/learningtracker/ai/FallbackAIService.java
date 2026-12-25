package com.learningtracker.ai;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.service.GeneratedQuestion;
import com.learningtracker.service.GeneratedTopic;
import com.learningtracker.service.NoteReview;

public class FallbackAIService implements IAIService {

	private static final Logger log = LoggerFactory.getLogger(FallbackAIService.class);

	private final IAIService primary;
	private final LocalAIService local;

	public FallbackAIService(IAIService primary, LocalAIService local) {
		this.primary = primary;
		this.local = local;
	}

	@Override
	public String provider() {
		return primary.provider();
	}

	@Override
	public List<GeneratedTopic> generatePlan(Aim aim) {
		try {
			return primary.generatePlan(aim);
		} catch (RuntimeException exception) {
			log.warn("AI plan generation failed for provider {}. Using the local plan. {}", primary.provider(), exception.getMessage());
			return local.generatePlan(aim);
		}
	}

	@Override
	public List<GeneratedQuestion> generateQuiz(Aim aim, DailyTask task) {
		try {
			return primary.generateQuiz(aim, task);
		} catch (RuntimeException exception) {
			log.warn("AI quiz generation failed for provider {}. Using the local quiz. {}", primary.provider(), exception.getMessage());
			return local.generateQuiz(aim, task);
		}
	}

	@Override
	public NoteReview reviewNote(String text) {
		try {
			return primary.reviewNote(text);
		} catch (RuntimeException exception) {
			log.warn("AI note review failed for provider {}. Using the local note review. {}", primary.provider(), exception.getMessage());
			return local.reviewNote(text);
		}
	}
}
