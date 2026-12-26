package com.learningtracker.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.learningtracker.domain.Aim;

public final class PlanFitter {

	private PlanFitter() {
	}

	public record FittedPlan(List<GeneratedTopic> topics, List<String> overflow) {
	}

	public static FittedPlan fit(List<GeneratedTopic> generated, Aim aim, LocalDate today) {
		int days = StudyRules.studyDays(today, aim.getEndDate());
		List<GeneratedTopic> clean = new ArrayList<>();
		if (generated != null) {
			for (GeneratedTopic topic : generated) {
				if (topic == null || topic.title() == null || topic.title().isBlank()) {
					continue;
				}
				int minutes = topic.minutes();
				if (minutes < 10) {
					minutes = 10;
				}
				if (minutes > aim.getDailyMinutes()) {
					minutes = aim.getDailyMinutes();
				}
				clean.add(new GeneratedTopic(clean.size() + 1, topic.title().trim(), minutes));
			}
		}
		if (clean.isEmpty()) {
			clean.add(new GeneratedTopic(1, aim.getTitle().trim(), aim.getDailyMinutes()));
		}
		if (clean.size() <= days) {
			return new FittedPlan(List.copyOf(clean), List.of());
		}
		List<String> overflow = clean.subList(days, clean.size()).stream().map(GeneratedTopic::title).toList();
		List<GeneratedTopic> kept = new ArrayList<>();
		for (int i = 0; i < days; i++) {
			GeneratedTopic topic = clean.get(i);
			kept.add(new GeneratedTopic(i + 1, topic.title(), topic.minutes()));
		}
		return new FittedPlan(List.copyOf(kept), overflow);
	}
}
