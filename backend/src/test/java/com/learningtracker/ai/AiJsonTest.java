package com.learningtracker.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.learningtracker.domain.Aim;
import com.learningtracker.service.GeneratedQuestion;
import com.learningtracker.service.GeneratedTopic;
import com.learningtracker.service.NoteReview;

class AiJsonTest {

	private final AiJson aiJson = new AiJson();

	@Test
	void readsPlanQuizAndNoteJsonFromAModelReply() {
		Aim aim = new Aim(UUID.randomUUID(), "Learn SQL joins", LocalDate.now().plusDays(14), 20);
		List<GeneratedTopic> topics = aiJson.topics(aiJson.parseModelJson("""
				```json
				{"topics":[{"title":"Inner join","minutes":20},{"title":"Left join","minutes":40}]}
				```
				"""), aim);
		assertEquals(2, topics.size());
		assertEquals("Inner join", topics.get(0).title());
		assertEquals(20, topics.get(1).minutes());

		List<GeneratedQuestion> questions = aiJson.questions(aiJson.parseModelJson("""
				{"questions":[
				  {"prompt":"Q1","options":["a","b","c","d"],"correctIndex":0,"reason":"A"},
				  {"prompt":"Q2","options":["a","b","c","d"],"correctIndex":1,"reason":"B"},
				  {"prompt":"Q3","options":["a","b","c","d"],"correctIndex":2,"reason":"C"}
				]}
				"""));
		assertEquals(3, questions.size());
		assertEquals(1, questions.get(1).correctIndex());

		NoteReview review = aiJson.note(aiJson.parseModelJson("""
				{"result":"CLEAR","sentence":"An inner join keeps matching rows."}
				"""), 24);
		assertEquals("CLEAR", review.result());
		assertEquals("An inner join keeps matching rows.", review.sentence());
	}

	@Test
	void rejectsAQuizWithoutFourOptions() {
		assertThrows(IllegalArgumentException.class, () -> aiJson.questions(aiJson.parseModelJson("""
				{"questions":[
				  {"prompt":"Q1","options":["a","b"],"correctIndex":0,"reason":"A"},
				  {"prompt":"Q2","options":["a","b","c","d"],"correctIndex":1,"reason":"B"},
				  {"prompt":"Q3","options":["a","b","c","d"],"correctIndex":2,"reason":"C"}
				]}
				""")));
	}
}
