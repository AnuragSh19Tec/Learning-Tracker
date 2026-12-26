package com.learningtracker.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.domain.Question;
import com.learningtracker.error.AppException;
import com.learningtracker.error.ErrorKind;
import com.learningtracker.repository.QuestionRepository;

@Service
public class QuestionSet {

	private final QuestionRepository questionRepository;
	private final IQuizGenerator quizGenerator;

	public QuestionSet(QuestionRepository questionRepository, IQuizGenerator quizGenerator) {
		this.questionRepository = questionRepository;
		this.quizGenerator = quizGenerator;
	}

	public List<Question> currentOrCreate(Aim aim, DailyTask task) {
		List<Question> existing = questionRepository.findByDailyTaskIdOrderBySortOrderAsc(task.getId());
		if (existing.size() > 5 || (!existing.isEmpty() && existing.size() < 3)) {
			questionRepository.deleteByDailyTaskId(task.getId());
			questionRepository.flush();
			existing = List.of();
		}
		if (!existing.isEmpty()) {
			return existing;
		}
		return create(aim, task);
	}

	public List<Question> replace(Aim aim, DailyTask task) {
		questionRepository.deleteByDailyTaskId(task.getId());
		questionRepository.flush();
		return create(aim, task);
	}

	private List<Question> create(Aim aim, DailyTask task) {
		List<GeneratedQuestion> generated = clamp(quizGenerator.generate(aim, task));
		int order = 1;
		for (GeneratedQuestion item : generated) {
			questionRepository.save(new Question(
					task.getId(),
					order++,
					item.prompt(),
					item.options(),
					item.correctIndex(),
					item.reason()));
		}
		return questionRepository.findByDailyTaskIdOrderBySortOrderAsc(task.getId());
	}

	private List<GeneratedQuestion> clamp(List<GeneratedQuestion> generated) {
		if (generated == null || generated.size() < 3) {
			throw new AppException(ErrorKind.INTERNAL, "A quiz needs 3 to 5 questions");
		}
		if (generated.size() > 5) {
			return generated.subList(0, 5);
		}
		return generated;
	}
}
