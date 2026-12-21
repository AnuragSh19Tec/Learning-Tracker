package com.learningtracker.ai;

import java.util.List;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.service.GeneratedQuestion;
import com.learningtracker.service.GeneratedTopic;
import com.learningtracker.service.NoteReview;

public interface IAIService {

	String provider();

	List<GeneratedTopic> generatePlan(Aim aim);

	List<GeneratedQuestion> generateQuiz(Aim aim, DailyTask task);

	NoteReview reviewNote(String text);
}
