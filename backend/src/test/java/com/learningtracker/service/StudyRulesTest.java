package com.learningtracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class StudyRulesTest {

	@Test
	void aimNeedsAFutureEndDateAndDailyMinutesBetweenTenAndOneHundredTwenty() {
		LocalDate today = LocalDate.of(2026, 12, 21);
		StudyRules.validateAim(today.plusDays(1), 20, today);

		ResponseStatusException past = assertThrows(
				ResponseStatusException.class,
				() -> StudyRules.validateAim(today, 20, today));
		assertEquals(HttpStatus.BAD_REQUEST, past.getStatusCode());

		ResponseStatusException shortDay = assertThrows(
				ResponseStatusException.class,
				() -> StudyRules.validateAim(today.plusDays(7), 5, today));
		assertEquals("Daily minutes must be between 10 and 120", shortDay.getReason());

		assertThrows(ResponseStatusException.class, () -> StudyRules.validatePlanTopics(0, List.of(), 20));
		assertThrows(ResponseStatusException.class, () -> StudyRules.validatePlanTopics(1, List.of(30), 20));
		assertEquals(15, StudyRules.studyDays(today, today.plusDays(14)));
	}

	@Test
	void quizScoreIgnoresFlaggedQuestionsAndNeedsThreeValidAnswers() {
		StudyRules.requireValidQuestionCount(3);
		assertThrows(ResponseStatusException.class, () -> StudyRules.requireValidQuestionCount(2));

		assertEquals(100, StudyRules.scorePercent(4, 4));
		assertEquals(50, StudyRules.scorePercent(2, 4));
		assertEquals(67, StudyRules.scorePercent(2, 3));
		assertTrue(StudyRules.passed(60));
		assertFalse(StudyRules.passed(59));
	}

	@Test
	void passAdvancesEvenWhenTheNoteIsVague() {
		assertEquals("ADVANCE", StudyRules.progressDecision(true, "CLEAR"));
		assertEquals("REPEAT", StudyRules.progressDecision(false, "CLEAR"));
		assertEquals("ADVANCE", StudyRules.progressDecision(true, "VAGUE"));
		assertEquals(10, StudyRules.shorterMinutes(20));
		assertEquals(10, StudyRules.shorterMinutes(10));
	}

	@Test
	void calendarMapsAdvanceAndRepeatAndMissedDaysFillTheGap() {
		assertEquals("ADVANCED", StudyRules.calendarOutcome("ADVANCE"));
		assertEquals("REPEATED", StudyRules.calendarOutcome("REPEAT"));
		assertEquals(
				List.of(LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 19), LocalDate.of(2026, 12, 20)),
				StudyRules.missedDates(LocalDate.of(2026, 12, 18), LocalDate.of(2026, 12, 21)));
		assertTrue(StudyRules.missedDates(LocalDate.of(2026, 12, 21), LocalDate.of(2026, 12, 21)).isEmpty());
	}

	@Test
	void remainingTopicsKeepTheUnfinishedTopicNextAndRejectAdvancedEdits() {
		UUID inner = UUID.randomUUID();
		UUID left = UUID.randomUUID();
		UUID practice = UUID.randomUUID();
		Set<UUID> remaining = Set.of(practice, left);

		StudyRules.requireRemainingReorder(remaining, List.of(practice, left), practice);

		assertThrows(
				ResponseStatusException.class,
				() -> StudyRules.requireRemainingReorder(remaining, List.of(practice, left, inner), practice));
		assertThrows(
				ResponseStatusException.class,
				() -> StudyRules.requireRemainingReorder(remaining, List.of(left, practice), practice));

		StudyRules.requireSplit(true, 2, List.of(10, 10), 20);
		assertThrows(ResponseStatusException.class, () -> StudyRules.requireSplit(false, 2, List.of(10, 10), 20));
		assertThrows(ResponseStatusException.class, () -> StudyRules.requireSplit(true, 1, List.of(20), 20));
		assertThrows(ResponseStatusException.class, () -> StudyRules.requireSplit(true, 2, List.of(10, 30), 20));
	}
}
