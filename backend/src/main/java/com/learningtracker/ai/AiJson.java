package com.learningtracker.ai;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningtracker.domain.Aim;
import com.learningtracker.service.GeneratedQuestion;
import com.learningtracker.service.GeneratedTopic;
import com.learningtracker.service.NoteReview;

@Component
public class AiJson {

	private final ObjectMapper objectMapper = new ObjectMapper();

	public JsonNode parseModelJson(String text) {
		if (text == null || text.isBlank()) {
			throw new IllegalArgumentException("The AI response was empty");
		}
		String trimmed = text.trim();
		if (trimmed.startsWith("```")) {
			int firstBreak = trimmed.indexOf('\n');
			int lastFence = trimmed.lastIndexOf("```");
			if (firstBreak >= 0 && lastFence > firstBreak) {
				trimmed = trimmed.substring(firstBreak + 1, lastFence).trim();
			}
		}
		int objectStart = trimmed.indexOf('{');
		int arrayStart = trimmed.indexOf('[');
		int start;
		if (objectStart < 0) {
			start = arrayStart;
		} else if (arrayStart < 0) {
			start = objectStart;
		} else {
			start = Math.min(objectStart, arrayStart);
		}
		if (start < 0) {
			throw new IllegalArgumentException("The AI response did not contain JSON");
		}
		try {
			return objectMapper.readTree(trimmed.substring(start));
		} catch (Exception exception) {
			throw new IllegalArgumentException("The AI response was not valid JSON", exception);
		}
	}

	public String write(Object value) {
		try {
			return objectMapper.writeValueAsString(value);
		} catch (Exception exception) {
			throw new IllegalStateException("Could not write JSON", exception);
		}
	}

	public List<GeneratedTopic> topics(JsonNode root, Aim aim) {
		JsonNode items = root.isArray() ? root : root.path("topics");
		if (!items.isArray() || items.isEmpty()) {
			throw new IllegalArgumentException("The AI plan needs at least one topic");
		}
		List<GeneratedTopic> topics = new ArrayList<>();
		int order = 1;
		for (JsonNode item : items) {
			String title = item.path("title").asText("").trim();
			int minutes = item.path("minutes").asInt(aim.getDailyMinutes());
			if (title.isEmpty()) {
				throw new IllegalArgumentException("Each AI topic needs a title");
			}
			if (minutes < 10) {
				minutes = 10;
			}
			if (minutes > aim.getDailyMinutes()) {
				minutes = aim.getDailyMinutes();
			}
			topics.add(new GeneratedTopic(order++, title, minutes));
		}
		return topics;
	}

	public List<GeneratedQuestion> questions(JsonNode root) {
		JsonNode items = root.isArray() ? root : root.path("questions");
		if (!items.isArray() || items.size() < 3 || items.size() > 5) {
			throw new IllegalArgumentException("An AI quiz needs 3 to 5 questions");
		}
		List<GeneratedQuestion> questions = new ArrayList<>();
		for (JsonNode item : items) {
			String prompt = item.path("prompt").asText("").trim();
			JsonNode optionsNode = item.path("options");
			if (prompt.isEmpty() || !optionsNode.isArray() || optionsNode.size() != 4) {
				throw new IllegalArgumentException("Each AI question needs four options");
			}
			List<String> options = new ArrayList<>();
			for (JsonNode option : optionsNode) {
				String value = option.asText("").trim();
				if (value.isEmpty()) {
					throw new IllegalArgumentException("Each AI option needs text");
				}
				options.add(value);
			}
			int correctIndex = item.path("correctIndex").asInt(-1);
			if (correctIndex < 0 || correctIndex > 3) {
				throw new IllegalArgumentException("Each AI question needs one correct index from 0 to 3");
			}
			String reason = item.path("reason").asText("").trim();
			if (reason.isEmpty()) {
				reason = "The correct option matches the topic.";
			}
			questions.add(new GeneratedQuestion(prompt, options, correctIndex, reason));
		}
		return questions;
	}

	public NoteReview note(JsonNode root, int wordCount) {
		String result = root.path("result").asText("").trim().toUpperCase();
		if (!"CLEAR".equals(result) && !"VAGUE".equals(result)) {
			throw new IllegalArgumentException("The AI note review must be CLEAR or VAGUE");
		}
		String sentence = root.path("sentence").asText("").trim();
		if (sentence.isEmpty()) {
			throw new IllegalArgumentException("The AI note review needs one sentence");
		}
		if (sentence.length() > 180) {
			sentence = sentence.substring(0, 177).trim() + "...";
		}
		return new NoteReview(result, wordCount, sentence);
	}

	public String geminiText(String body) {
		try {
			JsonNode root = objectMapper.readTree(body);
			JsonNode text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
			if (text.isMissingNode() || text.asText("").isBlank()) {
				throw new IllegalArgumentException("Gemini returned no text");
			}
			return text.asText();
		} catch (IllegalArgumentException exception) {
			throw exception;
		} catch (Exception exception) {
			throw new IllegalArgumentException("Gemini returned an unreadable response", exception);
		}
	}

	public String chatText(String body) {
		try {
			JsonNode root = objectMapper.readTree(body);
			JsonNode text = root.path("choices").path(0).path("message").path("content");
			if (text.isMissingNode() || text.asText("").isBlank()) {
				throw new IllegalArgumentException("The chat model returned no text");
			}
			return text.asText();
		} catch (IllegalArgumentException exception) {
			throw exception;
		} catch (Exception exception) {
			throw new IllegalArgumentException("The chat model returned an unreadable response", exception);
		}
	}
}
