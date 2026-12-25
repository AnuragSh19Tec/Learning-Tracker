package com.learningtracker.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.learningtracker.api.MissedQuestionResponse;
import com.learningtracker.api.NoteRequest;
import com.learningtracker.api.NoteResponse;
import com.learningtracker.api.ProgressResponse;
import com.learningtracker.api.QuestionResultResponse;
import com.learningtracker.api.QuizAnswerRequest;
import com.learningtracker.api.QuizQuestionResponse;
import com.learningtracker.api.QuizResponse;
import com.learningtracker.api.QuizResultResponse;
import com.learningtracker.api.QuizSubmitRequest;
import com.learningtracker.api.TodayStudyResponse;
import com.learningtracker.api.TodayTaskResponse;
import com.learningtracker.domain.Aim;
import com.learningtracker.domain.AimStatus;
import com.learningtracker.domain.Attempt;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.domain.LearningNote;
import com.learningtracker.domain.PlanStatus;
import com.learningtracker.domain.ProgressDecision;
import com.learningtracker.domain.ProgressReport;
import com.learningtracker.domain.Question;
import com.learningtracker.domain.StudyPlan;
import com.learningtracker.domain.Topic;
import com.learningtracker.domain.User;
import com.learningtracker.repository.AimRepository;
import com.learningtracker.repository.AttemptRepository;
import com.learningtracker.repository.DailyTaskRepository;
import com.learningtracker.repository.LearningNoteRepository;
import com.learningtracker.repository.ProgressDecisionRepository;
import com.learningtracker.repository.ProgressReportRepository;
import com.learningtracker.repository.QuestionRepository;
import com.learningtracker.repository.StudyPlanRepository;
import com.learningtracker.repository.TopicRepository;
import com.learningtracker.repository.UserRepository;

@Service
public class StudyService {

	private final UserRepository userRepository;
	private final AimRepository aimRepository;
	private final StudyPlanRepository studyPlanRepository;
	private final TopicRepository topicRepository;
	private final DailyTaskRepository dailyTaskRepository;
	private final QuestionRepository questionRepository;
	private final AttemptRepository attemptRepository;
	private final LearningNoteRepository learningNoteRepository;
	private final ProgressDecisionRepository progressDecisionRepository;
	private final ProgressReportRepository progressReportRepository;
	private final IQuizGenerator quizGenerator;
	private final INoteReviewer noteReviewer;
	private final HistoryService historyService;
	private final StudyNotificationService studyNotificationService;

	public StudyService(
			UserRepository userRepository,
			AimRepository aimRepository,
			StudyPlanRepository studyPlanRepository,
			TopicRepository topicRepository,
			DailyTaskRepository dailyTaskRepository,
			QuestionRepository questionRepository,
			AttemptRepository attemptRepository,
			LearningNoteRepository learningNoteRepository,
			ProgressDecisionRepository progressDecisionRepository,
			ProgressReportRepository progressReportRepository,
			IQuizGenerator quizGenerator,
			INoteReviewer noteReviewer,
			HistoryService historyService,
			StudyNotificationService studyNotificationService) {
		this.userRepository = userRepository;
		this.aimRepository = aimRepository;
		this.studyPlanRepository = studyPlanRepository;
		this.topicRepository = topicRepository;
		this.dailyTaskRepository = dailyTaskRepository;
		this.questionRepository = questionRepository;
		this.attemptRepository = attemptRepository;
		this.learningNoteRepository = learningNoteRepository;
		this.progressDecisionRepository = progressDecisionRepository;
		this.progressReportRepository = progressReportRepository;
		this.quizGenerator = quizGenerator;
		this.noteReviewer = noteReviewer;
		this.historyService = historyService;
		this.studyNotificationService = studyNotificationService;
	}

	@Transactional
	public TodayStudyResponse today(String email, UUID aimId) {
		Aim aim = requireStartedAim(email, aimId);
		historyService.catchUpMissedDays(aim);
		DailyTask pending = pendingTask(aim.getId());
		if (pending != null) {
			return toToday(pending, null);
		}
		DailyTask done = dailyTaskRepository.findFirstByAimIdAndStatusOrderByTaskDateDesc(aim.getId(), "DONE")
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No daily task yet"));
		return toToday(done, null);
	}

	@Transactional
	public TodayStudyResponse startSession(String email, UUID aimId) {
		Aim aim = requireStartedAim(email, aimId);
		historyService.catchUpMissedDays(aim);
		DailyTask task = requirePendingTask(aim.getId());
		task.startSession();
		return toToday(task, null);
	}

	@Transactional
	public TodayStudyResponse stopSession(String email, UUID aimId) {
		Aim aim = requireStartedAim(email, aimId);
		DailyTask task = requirePendingTask(aim.getId());
		task.stopSession();
		return toToday(task, null);
	}

	@Transactional
	public TodayStudyResponse finishSession(String email, UUID aimId) {
		Aim aim = requireStartedAim(email, aimId);
		DailyTask task = requirePendingTask(aim.getId());
		task.finishSession();
		return toToday(task, null);
	}

	@Transactional
	public QuizResponse quiz(String email, UUID aimId) {
		Aim aim = requireStartedAim(email, aimId);
		historyService.catchUpMissedDays(aim);
		DailyTask task = requirePendingTaskForUpdate(aim.getId());
		requireFinishedSession(task);
		List<Question> questions = ensureQuestions(aim, task);
		Attempt attempt = latestAttempt(task.getId());
		boolean submitted = attemptMatchesQuestions(attempt, questions);
		return new QuizResponse(
				submitted,
				questions.stream().map(this::toQuizQuestion).toList(),
				submitted ? toQuizResult(questions, attempt) : null);
	}

	@Transactional
	public QuizResponse retryQuiz(String email, UUID aimId) {
		Aim aim = requireStartedAim(email, aimId);
		DailyTask task = requirePendingTaskForUpdate(aim.getId());
		requireFinishedSession(task);
		Attempt latest = latestAttempt(task.getId());
		if (latest == null || latest.isPassed()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Retry is only available after a failed quiz");
		}
		questionRepository.deleteByDailyTaskId(task.getId());
		questionRepository.flush();
		List<Question> questions = ensureQuestions(aim, task);
		return new QuizResponse(false, questions.stream().map(this::toQuizQuestion).toList(), null);
	}

	@Transactional
	public QuizResultResponse submitQuiz(String email, UUID aimId, QuizSubmitRequest request) {
		Aim aim = requireStartedAim(email, aimId);
		DailyTask task = requirePendingTaskForUpdate(aim.getId());
		requireFinishedSession(task);
		List<Question> questions = ensureQuestions(aim, task);
		Attempt latest = latestAttempt(task.getId());
		if (attemptMatchesQuestions(latest, questions)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "The quiz is already submitted");
		}
		Map<UUID, QuizAnswerRequest> answers = request.answers().stream()
				.collect(Collectors.toMap(QuizAnswerRequest::questionId, Function.identity(), (left, right) -> left));
		List<StoredAnswer> stored = new ArrayList<>();
		List<QuestionResultResponse> results = new ArrayList<>();
		int valid = 0;
		int correctCount = 0;
		for (Question question : questions) {
			QuizAnswerRequest answer = answers.get(question.getId());
			if (answer == null) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Answer every question or flag it");
			}
			boolean flagged = answer.flagged();
			Integer selected = answer.selectedIndex();
			if (!flagged && (selected == null || selected < 0 || selected > 3)) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each valid question needs one option from 0 to 3");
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
		attemptRepository.save(new Attempt(task.getId(), score, passed, valid, writeAnswers(stored)));
		return new QuizResultResponse(score, passed, valid, results);
	}

	@Transactional
	public NoteResponse submitNote(String email, UUID aimId, NoteRequest request) {
		Aim aim = requireStartedAim(email, aimId);
		DailyTask task = requirePendingTask(aim.getId());
		Attempt attempt = latestAttempt(task.getId());
		if (attempt == null) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Submit the quiz before the note");
		}
		if (!attempt.isPassed()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Pass the quiz before the note");
		}
		if (learningNoteRepository.findByDailyTaskId(task.getId()).isPresent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "The note is already submitted");
		}
		NoteReview review = noteReviewer.review(request.text());
		learningNoteRepository.save(new LearningNote(
				task.getId(),
				request.text().trim(),
				review.wordCount(),
				review.result(),
				review.sentence()));
		String decision = StudyRules.progressDecision(attempt.isPassed(), review.result());
		progressDecisionRepository.save(new ProgressDecision(aim.getId(), task.getId(), decision));
		task.complete();
		historyService.recordCompletedDay(aim, task, decision, missedQuestions(task, attempt));
		String progressLine = ProgressLines.of(task.getTopicTitle(), attempt.getScorePercent(), review.sentence());
		progressReportRepository.save(new ProgressReport(
				aim.getId(),
				task.getId(),
				task.getTopicTitle(),
				attempt.getScorePercent(),
				review.sentence(),
				progressLine));
		studyNotificationService.progressReady(email, aim, progressLine);
		DailyTask next = createNextTask(aim, task, decision);
		if (next != null && next.isRepeatDay()) {
			studyNotificationService.remind(email, aim, next);
		}
		return new NoteResponse(review.result(), review.wordCount(), review.sentence(), decision, toTaskResponse(next));
	}

	@Transactional(readOnly = true)
	public ProgressResponse progress(String email, UUID aimId) {
		Aim aim = requireStartedAim(email, aimId);
		ProgressDecision decision = progressDecisionRepository.findFirstByAimIdOrderByCreatedAtDesc(aim.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No progress line yet"));
		DailyTask task = dailyTaskRepository.findById(decision.getDailyTaskId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No daily task yet"));
		Attempt attempt = latestAttempt(task.getId());
		if (attempt == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No quiz result yet");
		}
		LearningNote note = learningNoteRepository.findByDailyTaskId(task.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No learning note yet"));
		DailyTask pending = pendingTask(aim.getId());
		String line = progressReportRepository.findByDailyTaskId(task.getId())
				.map(ProgressReport::getProgressLine)
				.orElseGet(() -> ProgressLines.of(task.getTopicTitle(), attempt.getScorePercent(), note.getSentence()));
		return new ProgressResponse(
				task.getTopicTitle(),
				attempt.getScorePercent(),
				attempt.isPassed(),
				note.getResult(),
				note.getSentence(),
				decision.getDecision(),
				line,
				toTaskResponse(pending));
	}

	@Transactional(readOnly = true)
	public com.learningtracker.api.ProgressShareResponse share(String email, UUID aimId) {
		Aim aim = requireReadableAim(email, aimId);
		ProgressReport report = progressReportRepository.findFirstByAimIdOrderByCreatedAtDesc(aim.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No progress line yet"));
		return new com.learningtracker.api.ProgressShareResponse(
				report.getTopicTitle(),
				report.getScorePercent(),
				report.getNoteSentence(),
				report.getProgressLine(),
				studyNotificationService.whatsappUrl(report.getProgressLine()));
	}

	@Transactional
	public com.learningtracker.api.NotificationListResponse notifications(String email, UUID aimId) {
		Aim aim = requireStartedAim(email, aimId);
		historyService.catchUpMissedDays(aim);
		studyNotificationService.remind(email, aim, pendingTask(aim.getId()));
		return new com.learningtracker.api.NotificationListResponse(
				studyNotificationService.recent(aim.getId()).stream()
						.map(item -> new com.learningtracker.api.NotificationItemResponse(
								item.channel(),
								item.type(),
								item.text(),
								item.createdAt()))
						.toList());
	}

	List<Question> ensureQuestions(Aim aim, DailyTask task) {
		List<Question> existing = questionRepository.findByDailyTaskIdOrderBySortOrderAsc(task.getId());
		if (existing.size() > 5 || (!existing.isEmpty() && existing.size() < 3)) {
			questionRepository.deleteByDailyTaskId(task.getId());
			questionRepository.flush();
			existing = List.of();
		}
		if (!existing.isEmpty()) {
			return existing;
		}
		if (task.isRepeatDay()) {
			List<com.learningtracker.domain.MissedQuestion> missed = historyService.missedFor(aim.getId(), task.getTopicId());
			if (!missed.isEmpty()) {
				int order = 1;
				for (com.learningtracker.domain.MissedQuestion item : missed) {
					questionRepository.save(new Question(
							task.getId(),
							order++,
							item.getPrompt(),
							item.options(),
							item.getCorrectIndex(),
							item.getReason()));
				}
				if (order <= 3) {
					for (GeneratedQuestion item : quizGenerator.generate(aim, task)) {
						if (order > 4) {
							break;
						}
						boolean already = questionRepository.findByDailyTaskIdOrderBySortOrderAsc(task.getId()).stream()
								.anyMatch(question -> question.getPrompt().equals(item.prompt()));
						if (!already) {
							questionRepository.save(new Question(
									task.getId(),
									order++,
									item.prompt(),
									item.options(),
									item.correctIndex(),
									item.reason()));
						}
					}
				}
				List<Question> repeatQuestions = questionRepository.findByDailyTaskIdOrderBySortOrderAsc(task.getId());
				if (repeatQuestions.size() > 5) {
					repeatQuestions.subList(5, repeatQuestions.size()).forEach(questionRepository::delete);
				}
				return questionRepository.findByDailyTaskIdOrderBySortOrderAsc(task.getId());
			}
		}
		List<GeneratedQuestion> generated = clampQuiz(quizGenerator.generate(aim, task));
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

	private DailyTask createNextTask(Aim aim, DailyTask current, String decision) {
		if ("REPEAT".equals(decision)) {
			int minutes = StudyRules.shorterMinutes(current.getMinutes());
			return dailyTaskRepository.save(new DailyTask(
					aim.getId(),
					current.getTopicId(),
					LocalDate.now(),
					current.getTopicTitle(),
					"Review " + current.getTopicTitle() + " for " + minutes + " minutes",
					minutes,
					true));
		}
		Topic nextTopic = nextTopic(aim.getId(), current.getTopicId());
		if (nextTopic == null) {
			return null;
		}
		return dailyTaskRepository.save(new DailyTask(
				aim.getId(),
				nextTopic.getId(),
				LocalDate.now(),
				nextTopic.getTitle(),
				"Study " + nextTopic.getTitle() + " for " + nextTopic.getMinutes() + " minutes",
				nextTopic.getMinutes()));
	}

	private Topic nextTopic(UUID aimId, UUID currentTopicId) {
		StudyPlan plan = studyPlanRepository.findByAimId(aimId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Plan not generated yet"));
		List<Topic> topics = topicRepository.findByPlanIdOrderBySortOrderAsc(plan.getId());
		for (Topic topic : topics) {
			if (topic.getStatus() == com.learningtracker.domain.TopicStatus.REMAINING && !topic.getId().equals(currentTopicId)) {
				return topic;
			}
		}
		return null;
	}

	private TodayStudyResponse toToday(DailyTask task, TodayTaskResponse nextTask) {
		List<Question> questions = questionRepository.findByDailyTaskIdOrderBySortOrderAsc(task.getId());
		Attempt latest = latestAttempt(task.getId());
		boolean quizSubmitted = attemptMatchesQuestions(latest, questions);
		boolean quizPassed = latest != null && latest.isPassed();
		boolean noteSubmitted = learningNoteRepository.findByDailyTaskId(task.getId()).isPresent();
		String decision = progressDecisionRepository.findByDailyTaskId(task.getId())
				.map(ProgressDecision::getDecision)
				.orElse(null);
		List<MissedQuestionResponse> missed = task.isRepeatDay()
				? historyService.missedFor(task.getAimId(), task.getTopicId()).stream()
						.map(item -> new MissedQuestionResponse(item.getPrompt(), item.options()))
						.toList()
				: List.of();
		return new TodayStudyResponse(
				task.getId(),
				task.getTopicTitle(),
				task.getTaskText(),
				task.getMinutes(),
				task.getStatus(),
				task.getTaskDate(),
				task.isRepeatDay(),
				quizSubmitted,
				quizPassed,
				noteSubmitted,
				task.getSessionStatus(),
				task.currentElapsedSeconds(),
				decision,
				nextTask,
				missed);
	}

	private List<Question> missedQuestions(DailyTask task, Attempt attempt) {
		Map<UUID, StoredAnswer> stored = readAnswers(attempt.getAnswersJson()).stream()
				.collect(Collectors.toMap(StoredAnswer::questionId, Function.identity()));
		return questionRepository.findByDailyTaskIdOrderBySortOrderAsc(task.getId()).stream()
				.filter(question -> {
					StoredAnswer answer = stored.get(question.getId());
					return answer != null && !answer.flagged() && !answer.correct();
				})
				.toList();
	}

	private QuizQuestionResponse toQuizQuestion(Question question) {
		return new QuizQuestionResponse(question.getId(), question.getSortOrder(), question.getPrompt(), question.options());
	}

	private QuizResultResponse toQuizResult(List<Question> questions, Attempt attempt) {
		Map<UUID, StoredAnswer> stored = readAnswers(attempt.getAnswersJson()).stream()
				.collect(Collectors.toMap(StoredAnswer::questionId, Function.identity()));
		List<QuestionResultResponse> results = questions.stream().map(question -> {
			StoredAnswer answer = stored.get(question.getId());
			Integer selected = answer == null ? null : answer.selectedIndex();
			boolean flagged = answer != null && answer.flagged();
			boolean correct = answer != null && answer.correct();
			return new QuestionResultResponse(
					question.getId(),
					question.getPrompt(),
					selected,
					question.getCorrectIndex(),
					question.optionAt(question.getCorrectIndex()),
					question.getReason(),
					flagged,
					correct);
		}).toList();
		return new QuizResultResponse(attempt.getScorePercent(), attempt.isPassed(), attempt.getValidQuestionCount(), results);
	}

	TodayTaskResponse toTaskResponse(DailyTask task) {
		if (task == null) {
			return null;
		}
		return new TodayTaskResponse(task.getTopicTitle(), task.getTaskText(), task.getMinutes(), task.getStatus());
	}

	DailyTask pendingTask(UUID aimId) {
		return dailyTaskRepository.findByAimIdAndStatus(aimId, "PENDING").orElse(null);
	}

	private DailyTask requirePendingTask(UUID aimId) {
		DailyTask task = pendingTask(aimId);
		if (task == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No pending task for today");
		}
		return task;
	}

	private DailyTask requirePendingTaskForUpdate(UUID aimId) {
		DailyTask task = dailyTaskRepository.findByAimIdAndStatusForUpdate(aimId, "PENDING").orElse(null);
		if (task == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No pending task for today");
		}
		return task;
	}

	Aim requireStartedAim(String email, UUID aimId) {
		Aim aim = requireReadableAim(email, aimId);
		if (aim.getStatus() != AimStatus.ACTIVE) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Aim is archived");
		}
		return aim;
	}

	private Aim requireReadableAim(String email, UUID aimId) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required"));
		Aim aim = aimRepository.findByIdAndUserId(aimId, user.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aim not found"));
		StudyPlan plan = studyPlanRepository.findByAimId(aim.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Confirm the plan before studying"));
		if (plan.getStatus() != PlanStatus.CONFIRMED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Confirm the plan before studying");
		}
		return aim;
	}

	private DailyTask requireFinishedSession(DailyTask task) {
		if (!task.isSessionFinished()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Finish the study session before the quiz");
		}
		return task;
	}

	private Attempt latestAttempt(UUID taskId) {
		return attemptRepository.findFirstByDailyTaskIdOrderBySubmittedAtDesc(taskId).orElse(null);
	}

	private boolean attemptMatchesQuestions(Attempt attempt, List<Question> questions) {
		if (attempt == null || questions.isEmpty()) {
			return false;
		}
		java.util.Set<UUID> current = questions.stream().map(Question::getId).collect(Collectors.toSet());
		return readAnswers(attempt.getAnswersJson()).stream().anyMatch(answer -> current.contains(answer.questionId()));
	}

	private List<GeneratedQuestion> clampQuiz(List<GeneratedQuestion> generated) {
		if (generated == null || generated.size() < 3) {
			throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "A quiz needs 3 to 5 questions");
		}
		if (generated.size() > 5) {
			return generated.subList(0, 5);
		}
		return generated;
	}

	private String writeAnswers(List<StoredAnswer> answers) {
		StringBuilder json = new StringBuilder("[");
		for (int i = 0; i < answers.size(); i++) {
			StoredAnswer answer = answers.get(i);
			if (i > 0) {
				json.append(',');
			}
			json.append("{\"questionId\":\"").append(answer.questionId()).append("\",\"selectedIndex\":")
					.append(answer.selectedIndex() == null ? "null" : answer.selectedIndex())
					.append(",\"flagged\":").append(answer.flagged())
					.append(",\"correct\":").append(answer.correct())
					.append('}');
		}
		json.append(']');
		return json.toString();
	}

	private List<StoredAnswer> readAnswers(String json) {
		List<StoredAnswer> answers = new ArrayList<>();
		String body = json == null ? "" : json.trim();
		if (body.length() < 2) {
			return answers;
		}
		String inner = body.substring(1, body.length() - 1).trim();
		if (inner.isEmpty()) {
			return answers;
		}
		for (String part : inner.split("\\},\\{")) {
			String item = part.replace("{", "").replace("}", "");
			UUID questionId = null;
			Integer selectedIndex = null;
			boolean flagged = false;
			boolean correct = false;
			for (String field : item.split(",")) {
				String[] pair = field.split(":", 2);
				String key = pair[0].replace("\"", "").trim();
				String value = pair[1].replace("\"", "").trim();
				if ("questionId".equals(key)) {
					questionId = UUID.fromString(value);
				} else if ("selectedIndex".equals(key) && !"null".equals(value)) {
					selectedIndex = Integer.valueOf(value);
				} else if ("flagged".equals(key)) {
					flagged = Boolean.parseBoolean(value);
				} else if ("correct".equals(key)) {
					correct = Boolean.parseBoolean(value);
				}
			}
			answers.add(new StoredAnswer(questionId, selectedIndex, flagged, correct));
		}
		return answers;
	}
}
