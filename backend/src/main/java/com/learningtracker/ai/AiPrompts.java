package com.learningtracker.ai;

import java.time.LocalDate;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;

public final class AiPrompts {

	private AiPrompts() {
	}

	public static String plan(Aim aim) {
		int days = com.learningtracker.service.StudyRules.studyDays(LocalDate.now(), aim.getEndDate());
		return """
				Create an ordered study plan as JSON only.
				Aim title: %s
				End date: %s
				Daily minutes: %d
				Available study days: %d
				Break this exact subject into real study topics. Do not use a generic template.
				Each topic is one study day. Each minutes value must be between 10 and %d.
				Return {"topics":[{"title":"...","minutes":%d}]}
				Use at most %d topics.
				""".formatted(
				aim.getTitle(),
				aim.getEndDate(),
				aim.getDailyMinutes(),
				days,
				aim.getDailyMinutes(),
				aim.getDailyMinutes(),
				days);
	}

	public static String quiz(Aim aim, DailyTask task) {
		return """
				Write a quiz as JSON only for today's study task.
				Aim: %s
				Topic: %s
				Task: %s
				Return {"questions":[{"prompt":"...","options":["a","b","c","d"],"correctIndex":0,"reason":"one line"}]}
				Write 3 to 5 questions. Each question has exactly four options and one correctIndex from 0 to 3.
				""".formatted(aim.getTitle(), task.getTopicTitle(), task.getTaskText());
	}

	public static String note(String text) {
		return """
				Review this learning note as JSON only.
				Note: %s
				Return {"result":"CLEAR","sentence":"one sentence from the note"}
				Use CLEAR when the note explains the topic in the learner's own words.
				Use VAGUE when the note is too short or only says the work was done.
				The sentence must come from the note and stay on one line.
				""".formatted(text.replace("\"", "'"));
	}
}
