package com.learningtracker.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class StudyRules {

	private StudyRules() {
	}

	public static void validateAim(LocalDate endDate, int dailyMinutes, LocalDate today) {
		if (endDate == null || !endDate.isAfter(today)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date must be after today");
		}
		if (dailyMinutes < 10 || dailyMinutes > 120) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Daily minutes must be between 10 and 120");
		}
	}

	public static int studyDays(LocalDate today, LocalDate endDate) {
		if (today == null || endDate == null || !endDate.isAfter(today)) {
			return 1;
		}
		return (int) Math.max(1, ChronoUnit.DAYS.between(today, endDate) + 1);
	}

	public static void validatePlanTopics(int topicCount, List<Integer> minutes, int dailyMinutes) {
		if (topicCount < 1) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The plan must contain at least one topic");
		}
		for (Integer topicMinutes : minutes) {
			if (topicMinutes != null && topicMinutes > dailyMinutes) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each topic must fit the daily minutes");
			}
		}
	}

	public static void requireValidQuestionCount(int valid) {
		if (valid < 3) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An attempt needs at least 3 valid questions");
		}
	}

	public static int scorePercent(int correctCount, int valid) {
		return (int) Math.round(correctCount * 100.0 / valid);
	}

	public static boolean passed(int scorePercent) {
		return scorePercent >= 60;
	}

	public static String progressDecision(boolean passed, String noteResult) {
		return passed ? "ADVANCE" : "REPEAT";
	}

	public static int shorterMinutes(int minutes) {
		return Math.max(10, minutes / 2);
	}

	public static String calendarOutcome(String decision) {
		return "ADVANCE".equals(decision) ? "ADVANCED" : "REPEATED";
	}

	public static List<LocalDate> missedDates(LocalDate fromInclusive, LocalDate today) {
		List<LocalDate> dates = new ArrayList<>();
		if (fromInclusive == null || today == null) {
			return dates;
		}
		for (LocalDate date = fromInclusive; date.isBefore(today); date = date.plusDays(1)) {
			dates.add(date);
		}
		return dates;
	}

	public static void requireRemainingReorder(Set<UUID> remainingIds, List<UUID> requestedIds, UUID pendingTopicId) {
		if (requestedIds == null || requestedIds.size() != remainingIds.size()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reorder only the topics still left");
		}
		if (!remainingIds.equals(new HashSet<>(requestedIds))) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Advanced topics cannot be reordered or removed");
		}
		if (pendingTopicId != null && !requestedIds.get(0).equals(pendingTopicId)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "The unfinished topic stays next");
		}
	}

	public static void requireSplit(boolean remaining, int partCount, List<Integer> minutes, int dailyMinutes) {
		if (!remaining) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Advanced topics cannot be split");
		}
		if (partCount < 2) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A split needs two or more topics");
		}
		for (Integer partMinutes : minutes) {
			if (partMinutes != null && partMinutes > dailyMinutes) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each topic must fit the daily minutes");
			}
		}
	}
}
