package com.learningtracker.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learningtracker.api.NotificationItemResponse;
import com.learningtracker.api.NotificationListResponse;
import com.learningtracker.api.ProgressResponse;
import com.learningtracker.api.ProgressShareResponse;
import com.learningtracker.domain.Aim;
import com.learningtracker.domain.Attempt;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.domain.LearningNote;
import com.learningtracker.domain.ProgressDecision;
import com.learningtracker.domain.ProgressReport;
import com.learningtracker.error.AppException;
import com.learningtracker.error.ErrorKind;
import com.learningtracker.repository.DailyTaskRepository;
import com.learningtracker.repository.LearningNoteRepository;
import com.learningtracker.repository.ProgressDecisionRepository;
import com.learningtracker.repository.ProgressReportRepository;

@Service
public class StudyProgressService {

	private final AimAccess aimAccess;
	private final HistoryService historyService;
	private final StudySupport studySupport;
	private final ProgressDecisionRepository progressDecisionRepository;
	private final DailyTaskRepository dailyTaskRepository;
	private final LearningNoteRepository learningNoteRepository;
	private final ProgressReportRepository progressReportRepository;
	private final StudyNotificationService studyNotificationService;

	public StudyProgressService(
			AimAccess aimAccess,
			HistoryService historyService,
			StudySupport studySupport,
			ProgressDecisionRepository progressDecisionRepository,
			DailyTaskRepository dailyTaskRepository,
			LearningNoteRepository learningNoteRepository,
			ProgressReportRepository progressReportRepository,
			StudyNotificationService studyNotificationService) {
		this.aimAccess = aimAccess;
		this.historyService = historyService;
		this.studySupport = studySupport;
		this.progressDecisionRepository = progressDecisionRepository;
		this.dailyTaskRepository = dailyTaskRepository;
		this.learningNoteRepository = learningNoteRepository;
		this.progressReportRepository = progressReportRepository;
		this.studyNotificationService = studyNotificationService;
	}

	@Transactional(readOnly = true)
	public ProgressResponse progress(String email, UUID aimId) {
		Aim aim = aimAccess.requireStarted(email, aimId);
		ProgressDecision decision = progressDecisionRepository.findFirstByAimIdOrderByCreatedAtDesc(aim.getId())
				.orElseThrow(() -> new AppException(ErrorKind.NOT_FOUND, "No progress line yet"));
		DailyTask task = dailyTaskRepository.findById(decision.getDailyTaskId())
				.orElseThrow(() -> new AppException(ErrorKind.NOT_FOUND, "No daily task yet"));
		Attempt attempt = studySupport.latestAttempt(task.getId());
		if (attempt == null) {
			throw new AppException(ErrorKind.NOT_FOUND, "No quiz result yet");
		}
		LearningNote note = learningNoteRepository.findByDailyTaskId(task.getId())
				.orElseThrow(() -> new AppException(ErrorKind.NOT_FOUND, "No learning note yet"));
		DailyTask pending = studySupport.pendingTask(aim.getId());
		String line = progressReportRepository.findByDailyTaskId(task.getId())
				.map(ProgressReport::getProgressLine)
				.orElseGet(() -> ProgressLines.of(task.getTopicTitle(), attempt.getScorePercent(), note.getSentence()));
		return new ProgressResponse(
				task.getTopicTitle(),
				attempt.getScorePercent(),
				attempt.isPassed(),
				note.getResult(),
				note.getSentence(),
				decision.getDecision().name(),
				line,
				studySupport.toTaskResponse(pending));
	}

	@Transactional(readOnly = true)
	public ProgressShareResponse share(String email, UUID aimId) {
		Aim aim = aimAccess.requireReadable(email, aimId);
		ProgressReport report = progressReportRepository.findFirstByAimIdOrderByCreatedAtDesc(aim.getId())
				.orElseThrow(() -> new AppException(ErrorKind.NOT_FOUND, "No progress line yet"));
		return new ProgressShareResponse(
				report.getTopicTitle(),
				report.getScorePercent(),
				report.getNoteSentence(),
				report.getProgressLine());
	}

	@Transactional
	public NotificationListResponse notifications(String email, UUID aimId) {
		Aim aim = aimAccess.requireStarted(email, aimId);
		historyService.catchUpMissedDays(aim);
		studyNotificationService.remind(email, aim, studySupport.pendingTask(aim.getId()));
		return new NotificationListResponse(
				studyNotificationService.recent(aim.getId()).stream()
						.map(item -> new NotificationItemResponse(
								item.channel(),
								item.type(),
								item.text(),
								item.createdAt()))
						.toList());
	}
}
