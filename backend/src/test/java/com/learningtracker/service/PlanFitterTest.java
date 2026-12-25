package com.learningtracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.learningtracker.domain.Aim;

class PlanFitterTest {

	@Test
	void keepsTopicsThatFitTheDateWindowAndReturnsTheRestAsOverflow() {
		Aim aim = new Aim(UUID.randomUUID(), "Learn DSA", LocalDate.now().plusDays(1), 20);
		PlanFitter.FittedPlan fitted = PlanFitter.fit(
				List.of(
						new GeneratedTopic(1, "Arrays", 20),
						new GeneratedTopic(2, "Strings", 40),
						new GeneratedTopic(3, "Graphs", 20)),
				aim,
				LocalDate.now());

		assertEquals(2, fitted.topics().size());
		assertEquals("Arrays", fitted.topics().get(0).title());
		assertEquals(20, fitted.topics().get(1).minutes());
		assertEquals(List.of("Graphs"), fitted.overflow());
	}
}
