package com.learningtracker.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.learningtracker.api.QuestionResultResponse;
import com.learningtracker.api.QuizAnswerRequest;
import com.learningtracker.api.QuizResultResponse;
import com.learningtracker.api.QuizSubmitRequest;
import com.learningtracker.domain.Question;
import com.learningtracker.error.AppException;
import com.learningtracker.error.ErrorKind;

@Component
public class QuizScorer {

	public ScoredQuiz score(List<Question> questions, QuizSubmitRequest request) {
		Map<UUID, QuizAnswerRequest> answers = request.answers().stream()
				.collect(Collectors.toMap(QuizAnswerRequest::questionId, Function.identity(), (left, right) -> left));
		List<StoredAnswer> stored = new ArrayList<>();
		List<QuestionResultResponse> results = new ArrayList<>();
		int valid = 0;
		int correctCount = 0;
		for (Question question : questions) {
			QuizAnswerRequest answer = answers.get(question.getId());
			if (answer == null) {
				throw new AppException(ErrorKind.BAD_REQUEST, "Answer every question or flag it");
			}
			boolean flagged = answer.flagged();
			Integer selected = answer.selectedIndex();
			if (!flagged && (selected == null || selected < 0 || selected > 3)) {
				throw new AppException(ErrorKind.BAD_REQUEST, "Each valid question needs one option from 0 to 3");
			}
			boolean correct = !flagged && selected != null && selected == question.getCorrectIndex();
			if (!flagged) {
				valid++;
				if (correct) {
					correctCount++;
				}
			}
			stored.add(new StoredAnswer(question.getId(), selected, flagged, correct));
			results.add(new QuestionResultResponse(
					question.getId(),
					question.getPrompt(),
					selected,
					question.getCorrectIndex(),
					question.optionAt(question.getCorrectIndex()),
					question.getReason(),
					flagged,
					correct));
		}
		StudyRules.requireValidQuestionCount(valid);
		int score = StudyRules.scorePercent(correctCount, valid);
		boolean passed = StudyRules.passed(score);
		return new ScoredQuiz(score, passed, valid, stored, new QuizResultResponse(score, passed, valid, results));
	}

	public record ScoredQuiz(
			int score,
			boolean passed,
			int valid,
			List<StoredAnswer> stored,
			QuizResultResponse result) {
	}
}
