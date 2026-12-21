package com.learningtracker.ai;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.service.GeneratedQuestion;
import com.learningtracker.service.GeneratedTopic;
import com.learningtracker.service.LocalNoteReviewer;
import com.learningtracker.service.LocalPlanGenerator;
import com.learningtracker.service.LocalQuizGenerator;
import com.learningtracker.service.NoteReview;

@Service
public class LocalAIService implements IAIService {

	private final LocalPlanGenerator planGenerator;
	private final LocalQuizGenerator quizGenerator;
	private final LocalNoteReviewer noteReviewer;

	public LocalAIService(
			LocalPlanGenerator planGenerator,
			LocalQuizGenerator quizGenerator,
			LocalNoteReviewer noteReviewer) {
		this.planGenerator = planGenerator;
		this.quizGenerator = quizGenerator;
		this.noteReviewer = noteReviewer;
	}

	@Override
	public String provider() {
		return "local";
	}

	@Override
	public List<GeneratedTopic> generatePlan(Aim aim) {
		return planGenerator.generate(aim);
	}

	@Override
	public List<GeneratedQuestion> generateQuiz(Aim aim, DailyTask task) {
		return quizGenerator.generate(aim, task);
	}

	@Override
	public NoteReview reviewNote(String text) {
		return noteReviewer.review(text);
	}
}
