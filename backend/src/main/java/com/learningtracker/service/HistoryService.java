package com.learningtracker.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.learningtracker.api.ActiveAimResponse;
import com.learningtracker.api.CalendarResponse;
import com.learningtracker.api.DashboardResponse;
import com.learningtracker.api.PlanResponse;
import com.learningtracker.api.RemainingPlanRequest;
import com.learningtracker.api.SplitTopicRequest;
import com.learningtracker.api.StudyDayResponse;
import com.learningtracker.api.TodayTaskResponse;
import com.learningtracker.api.TopicResponse;
import com.learningtracker.domain.Aim;
import com.learningtracker.domain.AimStatus;
import com.learningtracker.domain.Attempt;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.domain.LearningNote;
import com.learningtracker.domain.MissedQuestion;
import com.learningtracker.domain.PlanStatus;
import com.learningtracker.domain.ProgressDecision;
import com.learningtracker.domain.ProgressReport;
import com.learningtracker.domain.Question;
import com.learningtracker.domain.StudyDay;
import com.learningtracker.domain.StudyPlan;
import com.learningtracker.domain.Topic;
import com.learningtracker.domain.TopicStatus;
import com.learningtracker.domain.User;
import com.learningtracker.repository.AimRepository;
import com.learningtracker.repository.AttemptRepository;
import com.learningtracker.repository.DailyTaskRepository;
import com.learningtracker.repository.LearningNoteRepository;
import com.learningtracker.repository.MissedQuestionRepository;
import com.learningtracker.repository.ProgressDecisionRepository;
import com.learningtracker.repository.ProgressReportRepository;
import com.learningtracker.repository.StudyDayRepository;
import com.learningtracker.repository.StudyPlanRepository;
import com.learningtracker.repository.TopicRepository;
import com.learningtracker.repository.UserRepository;

@Service
public class HistoryService {

	private final UserRepository userRepository;
	private final AimRepository aimRepository;
	private final StudyPlanRepository studyPlanRepository;
	private final TopicRepository topicRepository;
	private final DailyTaskRepository dailyTaskRepository;
	private final StudyDayRepository studyDayRepository;
	private final MissedQuestionRepository missedQuestionRepository;
	private final AttemptRepository attemptRepository;
	private final LearningNoteRepository learningNoteRepository;
	private final ProgressDecisionRepository progressDecisionRepository;
	private final ProgressReportRepository progressReportRepository;
	private final StudyNotificationService studyNotificationService;

	public HistoryService(
			UserRepository userRepository,
			AimRepository aimRepository,
			StudyPlanRepository studyPlanRepository,
			TopicRepository topicRepository,
			DailyTaskRepository dailyTaskRepository,
			StudyDayRepository studyDayRepository,
			MissedQuestionRepository missedQuestionRepository,
			AttemptRepository attemptRepository,
			LearningNoteRepository learningNoteRepository,
			ProgressDecisionRepository progressDecisionRepository,
			ProgressReportRepository progressReportRepository,
			StudyNotificationService studyNotificationService) {
		this.userRepository = userRepository;
		this.aimRepository = aimRepository;
		this.studyPlanRepository = studyPlanRepository;
		this.topicRepository = topicRepository;
		this.dailyTaskRepository = dailyTaskRepository;
		this.studyDayRepository = studyDayRepository;
		this.missedQuestionRepository = missedQuestionRepository;
		this.attemptRepository = attemptRepository;
		this.learningNoteRepository = learningNoteRepository;
		this.progressDecisionRepository = progressDecisionRepository;
		this.progressReportRepository = progressReportRepository;
		this.studyNotificationService = studyNotificationService;
	}

	@Transactional
	public DashboardResponse dashboard(String email, UUID aimId) {
		Aim aim = requireStartedAim(email, aimId);
		catchUpMissedDays(aim);
		List<StudyDayResponse> history = history(aim.getId());
		DailyTask pending = pendingTask(aim.getId());
		TodayTaskResponse today = pending == null
				? dailyTaskRepository.findFirstByAimIdAndStatusOrderByTaskDateDesc(aim.getId(), "DONE")
						.map(this::toTask)
						.orElse(null)
				: toTask(pending);
		studyNotificationService.remind(email, aim, pending);
		ProgressDecision latest = progressDecisionRepository.findFirstByAimIdOrderByCreatedAtDesc(aim.getId()).orElse(null);
		Integer latestScore = null;
		String noteResult = null;
		String progressLine = progressReportRepository.findFirstByAimIdOrderByCreatedAtDesc(aim.getId())
				.map(ProgressReport::getProgressLine)
				.orElse(null);
		if (latest != null) {
			Attempt attempt = attemptRepository.findByDailyTaskId(latest.getDailyTaskId()).orElse(null);
			LearningNote note = learningNoteRepository.findByDailyTaskId(latest.getDailyTaskId()).orElse(null);
			DailyTask task = dailyTaskRepository.findById(latest.getDailyTaskId()).orElse(null);
			if (attempt != null) {
				latestScore = attempt.getScorePercent();
			}
			if (note != null) {
				noteResult = note.getResult();
			}
			if (progressLine == null && attempt != null && note != null && task != null) {
				progressLine = ProgressLines.of(task.getTopicTitle(), attempt.getScorePercent(), note.getSentence());
			}
		}
		int daysLeft = (int) Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), aim.getEndDate()));
		return new DashboardResponse(
				aim.getId(),
				aim.getTitle(),
				aim.getEndDate(),
				aim.getDailyMinutes(),
				daysLeft,
				"CONFIRMED",
				history,
				today,
				latestScore,
				noteResult,
				streak(history),
				progressLine,
				progressLine == null ? null : studyNotificationService.whatsappUrl(progressLine));
	}

	@Transactional
	public CalendarResponse calendar(String email, UUID aimId) {
		Aim aim = requireStartedAim(email, aimId);
		catchUpMissedDays(aim);
		return new CalendarResponse(history(aim.getId()));
	}

	@Transactional
	public PlanResponse remaining(String email, UUID aimId, RemainingPlanRequest request) {
		Aim aim = requireStartedAim(email, aimId);
		StudyPlan plan = confirmedPlan(aim.getId());
		List<Topic> topics = topicRepository.findByPlanIdOrderBySortOrderAsc(plan.getId());
		List<Topic> remaining = topics.stream().filter(topic -> topic.getStatus() == TopicStatus.REMAINING).toList();
		if (request.topicIds().size() != remaining.size()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reorder only the topics still left");
		}
		Set<UUID> remainingIds = new HashSet<>();
		remaining.forEach(topic -> remainingIds.add(topic.getId()));
		if (!remainingIds.equals(new HashSet<>(request.topicIds()))) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Advanced topics cannot be reordered or removed");
		}
		DailyTask pending = pendingTask(aim.getId());
		if (pending != null && !request.topicIds().get(0).equals(pending.getTopicId())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "The unfinished topic stays next");
		}
		int order = 1;
		for (Topic topic : topics) {
			if (topic.getStatus() == TopicStatus.ADVANCED) {
				topic.replace(order++, topic.getTitle(), topic.getMinutes());
			}
		}
		for (UUID topicId : request.topicIds()) {
			Topic topic = remaining.stream().filter(item -> item.getId().equals(topicId)).findFirst().orElseThrow();
			topic.replace(order++, topic.getTitle(), topic.getMinutes());
		}
		return toPlanResponse(plan);
	}

	@Transactional
	public PlanResponse split(String email, UUID aimId, UUID topicId, SplitTopicRequest request) {
		Aim aim = requireStartedAim(email, aimId);
		StudyPlan plan = confirmedPlan(aim.getId());
		Topic topic = topicRepository.findByIdAndPlanId(topicId, plan.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found"));
		if (topic.getStatus() != TopicStatus.REMAINING) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Advanced topics cannot be split");
		}
		if (request.topics().size() < 2) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A split needs two or more topics");
		}
		for (SplitTopicRequest.SplitPartRequest part : request.topics()) {
			if (part.minutes() > aim.getDailyMinutes()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Each topic must fit the daily minutes");
			}
		}
		List<Topic> topics = topicRepository.findByPlanIdOrderBySortOrderAsc(plan.getId());
		int insertAt = topic.getSortOrder();
		int extra = request.topics().size() - 1;
		for (int i = topics.size() - 1; i >= 0; i--) {
			Topic current = topics.get(i);
			if (current.getSortOrder() > insertAt) {
				current.replace(current.getSortOrder() + extra, current.getTitle(), current.getMinutes());
			}
		}
		SplitTopicRequest.SplitPartRequest first = request.topics().get(0);
		topic.replace(insertAt, first.title().trim(), first.minutes());
		for (int i = 1; i < request.topics().size(); i++) {
			SplitTopicRequest.SplitPartRequest part = request.topics().get(i);
			topicRepository.save(new Topic(plan.getId(), insertAt + i, part.title().trim(), part.minutes()));
		}
		DailyTask pending = pendingTask(aim.getId());
		if (pending != null && pending.getTopicId().equals(topic.getId())) {
			pending.replaceTopic(
					topic.getId(),
					topic.getTitle(),
					pending.isRepeatDay()
							? "Review " + topic.getTitle() + " for " + pending.getMinutes() + " minutes"
							: "Study " + topic.getTitle() + " for " + topic.getMinutes() + " minutes",
					pending.isRepeatDay() ? pending.getMinutes() : topic.getMinutes());
		}
		return toPlanResponse(plan);
	}

	@Transactional
	public ActiveAimResponse seedWorkedWeek(String email) {
		User user = requireUser(email);
		aimRepository.findByUserIdAndStatus(user.getId(), AimStatus.ACTIVE).ifPresent(Aim::archive);
		Aim aim = aimRepository.save(new Aim(user.getId(), "Learn SQL joins", LocalDate.now().plusDays(14), 20));
		StudyPlan plan = studyPlanRepository.save(new StudyPlan(aim.getId()));
		List<String> titles = List.of(
				"Inner join",
				"Left join",
				"Right join",
				"Full join",
				"Join with filters",
				"Practice set",
				"Common join mistakes",
				"Timed practice");
		List<Topic> topics = new ArrayList<>();
		for (int i = 0; i < titles.size(); i++) {
			Topic topic = topicRepository.save(new Topic(plan.getId(), i + 1, titles.get(i), 20));
			if (i < 5) {
				topic.advance();
			}
			topics.add(topic);
		}
		plan.confirm();
		LocalDate today = LocalDate.now();
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(7), "Inner join", "ADVANCED"));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(6), "Left join", "ADVANCED"));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(5), "Right join", "REPEATED"));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(4), "Right join", "MISSED"));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(3), "Right join", "ADVANCED"));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(2), "Full join", "ADVANCED"));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(1), "Join with filters", "ADVANCED"));
		Topic practice = topics.get(5);
		dailyTaskRepository.save(new DailyTask(
				aim.getId(),
				practice.getId(),
				today,
				practice.getTitle(),
				"Study " + practice.getTitle() + " for " + practice.getMinutes() + " minutes",
				practice.getMinutes()));
		return new ActiveAimResponse(
				aim.getId(),
				aim.getTitle(),
				aim.getEndDate(),
				aim.getDailyMinutes(),
				aim.getStatus().name(),
				plan.getStatus().name(),
				new TodayTaskResponse(practice.getTitle(), "Study Practice set for 20 minutes", 20, "PENDING"));
	}

	@Transactional
	public void recordCompletedDay(Aim aim, DailyTask task, String decision, List<Question> missed) {
		String outcome = "ADVANCE".equals(decision) ? "ADVANCED" : "REPEATED";
		studyDayRepository.save(new StudyDay(aim.getId(), LocalDate.now(), task.getTopicTitle(), outcome));
		StudyPlan plan = confirmedPlan(aim.getId());
		Topic topic = topicRepository.findByIdAndPlanId(task.getTopicId(), plan.getId()).orElse(null);
		missedQuestionRepository.deleteByAimIdAndTopicId(aim.getId(), task.getTopicId());
		if ("ADVANCE".equals(decision)) {
			if (topic != null) {
				topic.advance();
			}
			return;
		}
		for (Question question : missed) {
			missedQuestionRepository.save(new MissedQuestion(aim.getId(), task.getTopicId(), question));
		}
	}

	@Transactional
	public void catchUpMissedDays(Aim aim) {
		DailyTask pending = pendingTask(aim.getId());
		if (pending == null) {
			return;
		}
		LocalDate today = LocalDate.now();
		LocalDate from = studyDayRepository.findFirstByAimIdOrderByStudyDateDesc(aim.getId())
				.map(day -> day.getStudyDate().plusDays(1))
				.orElse(pending.getTaskDate());
		for (LocalDate date = from; date.isBefore(today); date = date.plusDays(1)) {
			if (!studyDayRepository.existsByAimIdAndStudyDate(aim.getId(), date)) {
				studyDayRepository.save(new StudyDay(aim.getId(), date, pending.getTopicTitle(), "MISSED"));
			}
		}
		if (pending.getTaskDate().isBefore(today)) {
			pending.moveTo(today);
		}
	}

	List<MissedQuestion> missedFor(UUID aimId, UUID topicId) {
		return missedQuestionRepository.findByAimIdAndTopicId(aimId, topicId);
	}

	private List<StudyDayResponse> history(UUID aimId) {
		return studyDayRepository.findByAimIdOrderByStudyDateAsc(aimId).stream()
				.map(day -> new StudyDayResponse(day.getStudyDate(), day.getTopicTitle(), day.getOutcome()))
				.toList();
	}

	private int streak(List<StudyDayResponse> history) {
		int streak = 0;
		LocalDate expected = null;
		for (int i = history.size() - 1; i >= 0; i--) {
			StudyDayResponse day = history.get(i);
			if ("MISSED".equals(day.outcome())) {
				break;
			}
			if (expected != null && !day.date().equals(expected)) {
				break;
			}
			streak++;
			expected = day.date().minusDays(1);
		}
		return streak;
	}

	private PlanResponse toPlanResponse(StudyPlan plan) {
		List<TopicResponse> topics = topicRepository.findByPlanIdOrderBySortOrderAsc(plan.getId()).stream()
				.map(topic -> new TopicResponse(
						topic.getId(),
						topic.getSortOrder(),
						topic.getTitle(),
						topic.getMinutes(),
						topic.getStatus().name()))
				.toList();
		return new PlanResponse(plan.getStatus().name(), topics);
	}

	private TodayTaskResponse toTask(DailyTask task) {
		return new TodayTaskResponse(task.getTopicTitle(), task.getTaskText(), task.getMinutes(), task.getStatus());
	}

	private DailyTask pendingTask(UUID aimId) {
		return dailyTaskRepository.findByAimIdAndStatus(aimId, "PENDING").orElse(null);
	}

	private StudyPlan confirmedPlan(UUID aimId) {
		StudyPlan plan = studyPlanRepository.findByAimId(aimId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Confirm the plan before studying"));
		if (plan.getStatus() != PlanStatus.CONFIRMED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Confirm the plan before studying");
		}
		return plan;
	}

	private Aim requireStartedAim(String email, UUID aimId) {
		User user = requireUser(email);
		Aim aim = aimRepository.findByIdAndUserId(aimId, user.getId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aim not found"));
		if (aim.getStatus() != AimStatus.ACTIVE) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Aim is archived");
		}
		confirmedPlan(aim.getId());
		return aim;
	}

	private User requireUser(String email) {
		return userRepository.findByEmail(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication required"));
	}
}
