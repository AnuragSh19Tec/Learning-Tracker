package com.learningtracker.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.learningtracker.api.MissedQuestionResponse;
import com.learningtracker.api.QuestionResultResponse;
import com.learningtracker.api.QuizQuestionResponse;
import com.learningtracker.api.QuizResultResponse;
import com.learningtracker.api.TodayStudyResponse;
import com.learningtracker.api.TodayTaskResponse;
import com.learningtracker.domain.Attempt;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.domain.ProgressDecision;
import com.learningtracker.domain.Question;
import com.learningtracker.domain.TaskStatus;
import com.learningtracker.error.AppException;
import com.learningtracker.error.ErrorKind;
import com.learningtracker.repository.AttemptRepository;
import com.learningtracker.repository.DailyTaskRepository;
import com.learningtracker.repository.LearningNoteRepository;
import com.learningtracker.repository.MissedQuestionRepository;
import com.learningtracker.repository.ProgressDecisionRepository;
import com.learningtracker.repository.QuestionRepository;

@Service
public class StudySupport {

	private final DailyTaskRepository dailyTaskRepository;
	private final QuestionRepository questionRepository;
	private final AttemptRepository attemptRepository;
	private final LearningNoteRepository learningNoteRepository;
	private final ProgressDecisionRepository progressDecisionRepository;
	private final MissedQuestionRepository missedQuestionRepository;

	public StudySupport(
			DailyTaskRepository dailyTaskRepository,
			QuestionRepository questionRepository,
			AttemptRepository attemptRepository,
			LearningNoteRepository learningNoteRepository,
			ProgressDecisionRepository progressDecisionRepository,
			MissedQuestionRepository missedQuestionRepository) {
		this.dailyTaskRepository = dailyTaskRepository;
		this.questionRepository = questionRepository;
		this.attemptRepository = attemptRepository;
		this.learningNoteRepository = learningNoteRepository;
		this.progressDecisionRepository = progressDecisionRepository;
		this.missedQuestionRepository = missedQuestionRepository;
	}

	public DailyTask pendingTask(UUID aimId) {
		return dailyTaskRepository.findByAimIdAndStatus(aimId, TaskStatus.PENDING).orElse(null);
	}

	public DailyTask requirePendingTask(UUID aimId) {
		DailyTask task = pendingTask(aimId);
		if (task == null) {
			throw new AppException(ErrorKind.NOT_FOUND, "No pending task for today");
		}
		return task;
	}

	public DailyTask requirePendingTaskForUpdate(UUID aimId) {
		DailyTask task = dailyTaskRepository.findByAimIdAndStatusForUpdate(aimId, TaskStatus.PENDING).orElse(null);
		if (task == null) {
			throw new AppException(ErrorKind.NOT_FOUND, "No pending task for today");
		}
		return task;
	}

	public DailyTask latestDoneTask(UUID aimId) {
		return dailyTaskRepository.findFirstByAimIdAndStatusOrderByTaskDateDesc(aimId, TaskStatus.DONE)
				.orElseThrow(() -> new AppException(ErrorKind.NOT_FOUND, "No daily task yet"));
	}

	public void requireFinishedSession(DailyTask task) {
		if (!task.isSessionFinished()) {
			throw new AppException(ErrorKind.CONFLICT, "Finish the study session before the quiz");
		}
	}

	public Attempt latestAttempt(UUID taskId) {
		return attemptRepository.findFirstByDailyTaskIdOrderBySubmittedAtDesc(taskId).orElse(null);
	}

	public boolean attemptMatchesQuestions(Attempt attempt, List<Question> questions) {
		if (attempt == null || questions.isEmpty()) {
			return false;
		}
		Set<UUID> current = questions.stream().map(Question::getId).collect(Collectors.toSet());
		return readAnswers(attempt.getAnswersJson()).stream().anyMatch(answer -> current.contains(answer.questionId()));
	}

	public TodayStudyResponse toToday(DailyTask task) {
		List<Question> questions = questionRepository.findByDailyTaskIdOrderBySortOrderAsc(task.getId());
		Attempt latest = latestAttempt(task.getId());
		boolean quizSubmitted = attemptMatchesQuestions(latest, questions);
		boolean quizPassed = latest != null && latest.isPassed();
		boolean noteSubmitted = learningNoteRepository.findByDailyTaskId(task.getId()).isPresent();
		String decision = progressDecisionRepository.findByDailyTaskId(task.getId())
				.map(ProgressDecision::getDecision)
				.map(Enum::name)
				.orElse(null);
		List<MissedQuestionResponse> missed = task.isRepeatDay()
				? missedQuestionRepository.findByAimIdAndTopicId(task.getAimId(), task.getTopicId()).stream()
						.map(item -> new MissedQuestionResponse(item.getPrompt(), item.options()))
						.toList()
				: List.of();
		return new TodayStudyResponse(
				task.getId(),
				task.getTopicTitle(),
				task.getTaskText(),
				task.getMinutes(),
				task.getStatus().name(),
				task.getTaskDate(),
				task.isRepeatDay(),
				quizSubmitted,
				quizPassed,
				noteSubmitted,
				task.getSessionStatus().name(),
				task.currentElapsedSeconds(),
				decision,
				null,
				missed);
	}

	public TodayTaskResponse toTaskResponse(DailyTask task) {
		if (task == null) {
			return null;
		}
		return new TodayTaskResponse(
				task.getTopicTitle(),
				task.getTaskText(),
				task.getMinutes(),
				task.getStatus().name());
	}

	public QuizQuestionResponse toQuizQuestion(Question question) {
		return new QuizQuestionResponse(question.getId(), question.getSortOrder(), question.getPrompt(), question.options());
	}

	public QuizResultResponse toQuizResult(List<Question> questions, Attempt attempt) {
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

	public String writeAnswers(List<StoredAnswer> answers) {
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

	public List<StoredAnswer> readAnswers(String json) {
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
