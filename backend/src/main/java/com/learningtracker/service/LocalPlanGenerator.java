package com.learningtracker.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.learningtracker.domain.Aim;

@Service
public class LocalPlanGenerator implements IPlanGenerator {

	private static final List<String> SQL_JOIN_TOPICS = List.of(
			"Inner join",
			"Left join",
			"Right join",
			"Full join",
			"Join with filters",
			"Practice set");

	@Override
	public List<GeneratedTopic> generate(Aim aim) {
		int days = (int) ChronoUnit.DAYS.between(LocalDate.now(), aim.getEndDate());
		int count = Math.max(1, days);
		List<String> titles = titlesFor(aim.getTitle());
		if (titles.size() > count) {
			titles = titles.subList(0, count);
		}
		List<GeneratedTopic> topics = new ArrayList<>();
		for (int i = 0; i < titles.size(); i++) {
			topics.add(new GeneratedTopic(i + 1, titles.get(i), aim.getDailyMinutes()));
		}
		return topics;
	}

	private List<String> titlesFor(String aimTitle) {
		String normalized = aimTitle.toLowerCase(Locale.ROOT);
		if (normalized.contains("sql") && normalized.contains("join")) {
			return new ArrayList<>(SQL_JOIN_TOPICS);
		}
		return new ArrayList<>(List.of(
				"Start " + aimTitle,
				"Core ideas",
				"Worked examples",
				"Practice set"));
	}
}
