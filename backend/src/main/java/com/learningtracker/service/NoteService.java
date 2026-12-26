package com.learningtracker.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learningtracker.api.NoteRequest;
import com.learningtracker.api.NoteResponse;
import com.learningtracker.domain.Aim;
import com.learningtracker.domain.Attempt;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.domain.LearningNote;
import com.learningtracker.domain.ProgressDecision;
import com.learningtracker.domain.ProgressDecisionType;
import com.learningtracker.domain.ProgressReport;
import com.learningtracker.domain.StudyPlan;
import com.learningtracker.domain.Topic;
import com.learningtracker.domain.TopicStatus;
import com.learningtracker.error.AppException;
import com.learningtracker.error.ErrorKind;
import com.learningtracker.repository.DailyTaskRepository;
import com.learningtracker.repository.LearningNoteRepository;
import com.learningtracker.repository.ProgressDecisionRepository;
import com.learningtracker.repository.ProgressReportRepository;
import com.learningtracker.repository.TopicRepository;

@Service
public class NoteService {

	private final AimAccess aimAccess;
	private final StudySupport studySupport;
	private final INoteReviewer noteReviewer;
	private final LearningNoteRepository learningNoteRepository;
	private final ProgressDecisionRepository progressDecisionRepository;
	private final ProgressReportRepository progressReportRepository;
	private final DailyTaskRepository dailyTaskRepository;
	private final TopicRepository topicRepository;
	private final HistoryService historyService;
	private final StudyNotificationService studyNotificationService;

	public NoteService(
			AimAccess aimAccess,
			StudySupport studySupport,
			INoteReviewer noteReviewer,
			LearningNoteRepository learningNoteRepository,
			ProgressDecisionRepository progressDecisionRepository,
			ProgressReportRepository progressReportRepository,
			DailyTaskRepository dailyTaskRepository,
			TopicRepository topicRepository,
			HistoryService historyService,
			StudyNotificationService studyNotificationService) {
		this.aimAccess = aimAccess;
		this.studySupport = studySupport;
		this.noteReviewer = noteReviewer;
		this.learningNoteRepository = learningNoteRepository;
		this.progressDecisionRepository = progressDecisionRepository;
		this.progressReportRepository = progressReportRepository;
		this.dailyTaskRepository = dailyTaskRepository;
		this.topicRepository = topicRepository;
		this.historyService = historyService;
		this.studyNotificationService = studyNotificationService;
	}

	@Transactional
	public NoteResponse submitNote(String email, UUID aimId, NoteRequest request) {
		Aim aim = aimAccess.requireStarted(email, aimId);
		DailyTask task = studySupport.requirePendingTask(aim.getId());
		Attempt attempt = studySupport.latestAttempt(task.getId());
		if (attempt == null) {
			throw new AppException(ErrorKind.CONFLICT, "Submit the quiz before the note");
		}
		if (!attempt.isPassed()) {
			throw new AppException(ErrorKind.CONFLICT, "Pass the quiz before the note");
		}
		if (learningNoteRepository.findByDailyTaskId(task.getId()).isPresent()) {
			throw new AppException(ErrorKind.CONFLICT, "The note is already submitted");
		}
		NoteReview review = noteReviewer.review(request.text());
		learningNoteRepository.save(new LearningNote(
				task.getId(),
				request.text().trim(),
				review.wordCount(),
				review.result(),
				review.sentence()));
		ProgressDecisionType decision = StudyRules.progressDecision(attempt.isPassed());
		progressDecisionRepository.save(new ProgressDecision(aim.getId(), task.getId(), decision));
		task.complete();
		historyService.recordCompletedDay(aim, task, decision);
		String progressLine = ProgressLines.of(task.getTopicTitle(), attempt.getScorePercent(), review.sentence());
		progressReportRepository.save(new ProgressReport(
				aim.getId(),
				task.getId(),
				task.getTopicTitle(),
				attempt.getScorePercent(),
				review.sentence(),
				progressLine));
		studyNotificationService.progressReady(email, aim, progressLine);
		DailyTask next = createNextTask(aim, task);
		return new NoteResponse(review.result(), review.wordCount(), review.sentence(), decision.name(), studySupport.toTaskResponse(next));
	}

	private DailyTask createNextTask(Aim aim, DailyTask current) {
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
		StudyPlan plan = aimAccess.requireConfirmedPlan(aimId);
		List<Topic> topics = topicRepository.findByPlanIdOrderBySortOrderAsc(plan.getId());
		for (Topic topic : topics) {
			if (topic.getStatus() == TopicStatus.REMAINING && !topic.getId().equals(currentTopicId)) {
				return topic;
			}
		}
		return null;
	}
}
