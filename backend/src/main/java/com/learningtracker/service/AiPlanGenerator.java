package com.learningtracker.service;

import java.util.List;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.learningtracker.ai.IAIService;
import com.learningtracker.domain.Aim;

@Service
@Primary
public class AiPlanGenerator implements IPlanGenerator {

	private final IAIService aiService;

	public AiPlanGenerator(IAIService aiService) {
		this.aiService = aiService;
	}

	@Override
	public List<GeneratedTopic> generate(Aim aim) {
		return aiService.generatePlan(aim);
	}
}
