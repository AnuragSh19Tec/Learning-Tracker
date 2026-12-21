package com.learningtracker.service;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.learningtracker.ai.IAIService;
import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;

@Service
@Primary
public class AiQuizGenerator implements IQuizGenerator {

	private final IAIService aiService;

	public AiQuizGenerator(IAIService aiService) {
		this.aiService = aiService;
	}

	@Override
	public List<GeneratedQuestion> generate(Aim aim, DailyTask task) {
		return aiService.generateQuiz(aim, task);
	}
}
