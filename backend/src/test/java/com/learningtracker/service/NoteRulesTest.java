package com.learningtracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class NoteRulesTest {

	private final LocalNoteReviewer reviewer = new LocalNoteReviewer();

	@Test
	void emptyNoteIsRejectedAndShortOrStockNotesAreVague() {
		ResponseStatusException empty = assertThrows(ResponseStatusException.class, () -> reviewer.review("  "));
		assertEquals(HttpStatus.BAD_REQUEST, empty.getStatusCode());

		assertEquals("VAGUE", reviewer.review("done").result());
		assertEquals("VAGUE", reviewer.review("revised").result());
		assertEquals("VAGUE", reviewer.review("I studied").result());
		assertEquals("VAGUE", reviewer.review("Inner join keeps matching rows.").result());
	}

	@Test
	void aClearNoteKeepsOneSentenceForTheProgressLine() {
		NoteReview review = reviewer.review(
				"An inner join keeps only the rows that match in both tables. I checked the ON clause with customer and order ids and saw unmatched rows drop out of the result.");
		assertEquals("CLEAR", review.result());
		assertTrue(review.wordCount() >= 20);
		assertEquals("An inner join keeps only the rows that match in both tables.", review.sentence());
		assertEquals(
				"Inner join, 100%, An inner join keeps only the rows that match in both tables.",
				ProgressLines.of("Inner join", 100, review.sentence()));
	}
}
