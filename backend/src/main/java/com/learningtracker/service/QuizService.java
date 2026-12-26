package com.learningtracker.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learningtracker.api.QuizResponse;
import com.learningtracker.api.QuizResultResponse;
import com.learningtracker.api.QuizSubmitRequest;
import com.learningtracker.domain.Aim;
import com.learningtracker.domain.Attempt;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.domain.Question;
import com.learningtracker.error.AppException;
import com.learningtracker.error.ErrorKind;
import com.learningtracker.repository.AttemptRepository;

@Service
public class QuizService {

	private final AimAccess aimAccess;
	private final HistoryService historyService;
	private final StudySupport studySupport;
	private final QuestionSet questionSet;
	private final QuizScorer quizScorer;
	private final AttemptRepository attemptRepository;

	public QuizService(
			AimAccess aimAccess,
			HistoryService historyService,
			StudySupport studySupport,
			QuestionSet questionSet,
			QuizScorer quizScorer,
			AttemptRepository attemptRepository) {
		this.aimAccess = aimAccess;
		this.historyService = historyService;
		this.studySupport = studySupport;
		this.questionSet = questionSet;
		this.quizScorer = quizScorer;
		this.attemptRepository = attemptRepository;
	}

	@Transactional
	public QuizResponse quiz(String email, UUID aimId) {
		Aim aim = aimAccess.requireStarted(email, aimId);
		historyService.catchUpMissedDays(aim);
		DailyTask task = studySupport.requirePendingTaskForUpdate(aim.getId());
		studySupport.requireFinishedSession(task);
		List<Question> questions = questionSet.currentOrCreate(aim, task);
		Attempt attempt = studySupport.latestAttempt(task.getId());
		boolean submitted = studySupport.attemptMatchesQuestions(attempt, questions);
		return new QuizResponse(
				submitted,
				questions.stream().map(studySupport::toQuizQuestion).toList(),
				submitted ? studySupport.toQuizResult(questions, attempt) : null);
	}

	@Transactional
	public QuizResponse retryQuiz(String email, UUID aimId) {
		Aim aim = aimAccess.requireStarted(email, aimId);
		DailyTask task = studySupport.requirePendingTaskForUpdate(aim.getId());
		studySupport.requireFinishedSession(task);
		Attempt latest = studySupport.latestAttempt(task.getId());
		if (latest == null || latest.isPassed()) {
			throw new AppException(ErrorKind.CONFLICT, "Retry is only available after a failed quiz");
		}
		List<Question> questions = questionSet.replace(aim, task);
		return new QuizResponse(false, questions.stream().map(studySupport::toQuizQuestion).toList(), null);
	}

	@Transactional
	public QuizResultResponse submitQuiz(String email, UUID aimId, QuizSubmitRequest request) {
		Aim aim = aimAccess.requireStarted(email, aimId);
		DailyTask task = studySupport.requirePendingTaskForUpdate(aim.getId());
		studySupport.requireFinishedSession(task);
		List<Question> questions = questionSet.currentOrCreate(aim, task);
		Attempt latest = studySupport.latestAttempt(task.getId());
		if (studySupport.attemptMatchesQuestions(latest, questions)) {
			throw new AppException(ErrorKind.CONFLICT, "The quiz is already submitted");
		}
		QuizScorer.ScoredQuiz scored = quizScorer.score(questions, request);
		attemptRepository.save(new Attempt(
				task.getId(),
				scored.score(),
				scored.passed(),
				scored.valid(),
				studySupport.writeAnswers(scored.stored())));
		return scored.result();
	}
}
