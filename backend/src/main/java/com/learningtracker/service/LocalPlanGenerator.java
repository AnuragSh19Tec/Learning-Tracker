package com.learningtracker.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.learningtracker.domain.Aim;

@Service
public class LocalPlanGenerator implements IPlanGenerator {

	@Override
	public List<GeneratedTopic> generate(Aim aim) {
		int days = StudyRules.studyDays(LocalDate.now(), aim.getEndDate());
		List<String> titles = outline(aim.getTitle(), days);
		List<GeneratedTopic> topics = new ArrayList<>();
		for (int i = 0; i < titles.size(); i++) {
			topics.add(new GeneratedTopic(i + 1, titles.get(i), aim.getDailyMinutes()));
		}
		return topics;
	}

	static List<String> outline(String aimTitle, int days) {
		String subject = aimTitle == null ? "" : aimTitle.trim();
		if (subject.isEmpty()) {
			subject = "Study goal";
		}
		int count = Math.max(1, Math.min(days, suggestedCount(subject, days)));
		List<String> titles = new ArrayList<>();
		if (count == 1) {
			titles.add(subject);
			return titles;
		}
		titles.add(subject + ": foundations");
		for (int i = 2; i < count; i++) {
			titles.add(subject + ": practice " + (i - 1));
		}
		titles.add(subject + ": review");
		return titles;
	}

	private static int suggestedCount(String subject, int days) {
		int words = subject.split("\\s+").length;
		return Math.min(days, Math.max(2, Math.min(6, words + 2)));
	}
}
