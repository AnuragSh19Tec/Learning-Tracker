package com.learningtracker.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learningtracker.api.ActiveAimResponse;
import com.learningtracker.api.CalendarResponse;
import com.learningtracker.api.DashboardResponse;
import com.learningtracker.api.GoalOverviewResponse;
import com.learningtracker.api.StudyDayResponse;
import com.learningtracker.api.TodayTaskResponse;
import com.learningtracker.domain.Aim;
import com.learningtracker.domain.AimStatus;
import com.learningtracker.domain.Attempt;
import com.learningtracker.domain.CalendarOutcome;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.domain.LearningNote;
import com.learningtracker.domain.ProgressDecision;
import com.learningtracker.domain.ProgressDecisionType;
import com.learningtracker.domain.ProgressReport;
import com.learningtracker.domain.StudyDay;
import com.learningtracker.domain.StudyPlan;
import com.learningtracker.domain.TaskStatus;
import com.learningtracker.domain.Topic;
import com.learningtracker.domain.User;
import com.learningtracker.repository.AimRepository;
import com.learningtracker.repository.AttemptRepository;
import com.learningtracker.repository.DailyTaskRepository;
import com.learningtracker.repository.LearningNoteRepository;
import com.learningtracker.repository.ProgressDecisionRepository;
import com.learningtracker.repository.ProgressReportRepository;
import com.learningtracker.repository.StudyDayRepository;
import com.learningtracker.repository.StudyPlanRepository;
import com.learningtracker.repository.TopicRepository;

@Service
public class HistoryService {

	private final AimAccess aimAccess;
	private final AimService aimService;
	private final AimRepository aimRepository;
	private final StudyPlanRepository studyPlanRepository;
	private final TopicRepository topicRepository;
	private final DailyTaskRepository dailyTaskRepository;
	private final StudyDayRepository studyDayRepository;
	private final AttemptRepository attemptRepository;
	private final LearningNoteRepository learningNoteRepository;
	private final ProgressDecisionRepository progressDecisionRepository;
	private final ProgressReportRepository progressReportRepository;
	private final StudySupport studySupport;
	private final StudyNotificationService studyNotificationService;

	public HistoryService(
			AimAccess aimAccess,
			AimService aimService,
			AimRepository aimRepository,
			StudyPlanRepository studyPlanRepository,
			TopicRepository topicRepository,
			DailyTaskRepository dailyTaskRepository,
			StudyDayRepository studyDayRepository,
			AttemptRepository attemptRepository,
			LearningNoteRepository learningNoteRepository,
			ProgressDecisionRepository progressDecisionRepository,
			ProgressReportRepository progressReportRepository,
			StudySupport studySupport,
			StudyNotificationService studyNotificationService) {
		this.aimAccess = aimAccess;
		this.aimService = aimService;
		this.aimRepository = aimRepository;
		this.studyPlanRepository = studyPlanRepository;
		this.topicRepository = topicRepository;
		this.dailyTaskRepository = dailyTaskRepository;
		this.studyDayRepository = studyDayRepository;
		this.attemptRepository = attemptRepository;
		this.learningNoteRepository = learningNoteRepository;
		this.progressDecisionRepository = progressDecisionRepository;
		this.progressReportRepository = progressReportRepository;
		this.studySupport = studySupport;
		this.studyNotificationService = studyNotificationService;
	}

	@Transactional
	public List<GoalOverviewResponse> overviews(String email) {
		return aimService.list(email).stream()
				.map(aim -> new GoalOverviewResponse(
						aim,
						"CONFIRMED".equals(aim.planStatus()) ? dashboard(email, aim.aimId()) : null))
				.toList();
	}

	@Transactional
	public DashboardResponse dashboard(String email, UUID aimId) {
		Aim aim = aimAccess.requireReadable(email, aimId);
		if (aim.getStatus() == AimStatus.ACTIVE) {
			catchUpMissedDays(aim);
		}
		List<StudyDayResponse> history = history(aim.getId());
		DailyTask pending = studySupport.pendingTask(aim.getId());
		TodayTaskResponse today = pending == null
				? dailyTaskRepository.findFirstByAimIdAndStatusOrderByTaskDateDesc(aim.getId(), TaskStatus.DONE)
						.map(studySupport::toTaskResponse)
						.orElse(null)
				: studySupport.toTaskResponse(pending);
		studyNotificationService.remind(email, aim, pending);
		ProgressDecision latest = progressDecisionRepository.findFirstByAimIdOrderByCreatedAtDesc(aim.getId()).orElse(null);
		Integer latestScore = null;
		String noteResult = null;
		String progressLine = progressReportRepository.findFirstByAimIdOrderByCreatedAtDesc(aim.getId())
				.map(ProgressReport::getProgressLine)
				.orElse(null);
		if (latest != null) {
			Attempt attempt = attemptRepository.findFirstByDailyTaskIdOrderBySubmittedAtDesc(latest.getDailyTaskId()).orElse(null);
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
				progressLine);
	}

	@Transactional
	public CalendarResponse calendar(String email, UUID aimId) {
		Aim aim = aimAccess.requireReadable(email, aimId);
		if (aim.getStatus() == AimStatus.ACTIVE) {
			catchUpMissedDays(aim);
		}
		return new CalendarResponse(history(aim.getId()));
	}

	@Transactional
	public ActiveAimResponse seedWorkedWeek(String email) {
		User user = aimAccess.requireUser(email);
		for (Aim existing : aimRepository.findByUserIdAndStatusOrderByCreatedAtAsc(user.getId(), AimStatus.ACTIVE)) {
			if ("Learn SQL joins".equalsIgnoreCase(existing.getTitle())) {
				existing.archive();
			}
		}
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
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(7), "Inner join", CalendarOutcome.ADVANCED));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(6), "Left join", CalendarOutcome.ADVANCED));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(5), "Right join", CalendarOutcome.REPEATED));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(4), "Right join", CalendarOutcome.MISSED));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(3), "Right join", CalendarOutcome.ADVANCED));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(2), "Full join", CalendarOutcome.ADVANCED));
		studyDayRepository.save(new StudyDay(aim.getId(), today.minusDays(1), "Join with filters", CalendarOutcome.ADVANCED));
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
	public void recordCompletedDay(Aim aim, DailyTask task, ProgressDecisionType decision) {
		studyDayRepository.save(new StudyDay(
				aim.getId(),
				LocalDate.now(),
				task.getTopicTitle(),
				StudyRules.calendarOutcome(decision)));
		StudyPlan plan = aimAccess.requireConfirmedPlan(aim.getId());
		Topic topic = topicRepository.findByIdAndPlanId(task.getTopicId(), plan.getId()).orElse(null);
		if (topic != null) {
			topic.advance();
		}
	}

	@Transactional
	public void catchUpMissedDays(Aim aim) {
		DailyTask pending = studySupport.pendingTask(aim.getId());
		if (pending == null) {
			return;
		}
		LocalDate today = LocalDate.now();
		LocalDate from = studyDayRepository.findFirstByAimIdOrderByStudyDateDesc(aim.getId())
				.map(day -> day.getStudyDate().plusDays(1))
				.orElse(pending.getTaskDate());
		for (LocalDate date : StudyRules.missedDates(from, today)) {
			if (!studyDayRepository.existsByAimIdAndStudyDate(aim.getId(), date)) {
				studyDayRepository.save(new StudyDay(aim.getId(), date, pending.getTopicTitle(), CalendarOutcome.MISSED));
			}
		}
		if (pending.getTaskDate().isBefore(today)) {
			pending.moveTo(today);
		}
	}

	private List<StudyDayResponse> history(UUID aimId) {
		return studyDayRepository.findByAimIdOrderByStudyDateAsc(aimId).stream()
				.map(day -> new StudyDayResponse(day.getStudyDate(), day.getTopicTitle(), day.getOutcome().name()))
				.toList();
	}

	private int streak(List<StudyDayResponse> history) {
		int streak = 0;
		LocalDate expected = null;
		for (int i = history.size() - 1; i >= 0; i--) {
			StudyDayResponse day = history.get(i);
			if (CalendarOutcome.MISSED.name().equals(day.outcome())) {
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
}
