package com.learningtracker.service;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learningtracker.api.TodayStudyResponse;
import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;

@Service
public class StudySessionService {

	private final AimAccess aimAccess;
	private final HistoryService historyService;
	private final StudySupport studySupport;

	public StudySessionService(AimAccess aimAccess, HistoryService historyService, StudySupport studySupport) {
		this.aimAccess = aimAccess;
		this.historyService = historyService;
		this.studySupport = studySupport;
	}

	@Transactional
	public TodayStudyResponse today(String email, UUID aimId) {
		Aim aim = aimAccess.requireStarted(email, aimId);
		historyService.catchUpMissedDays(aim);
		DailyTask pending = studySupport.pendingTask(aim.getId());
		if (pending != null) {
			return studySupport.toToday(pending);
		}
		return studySupport.toToday(studySupport.latestDoneTask(aim.getId()));
	}

	@Transactional
	public TodayStudyResponse startSession(String email, UUID aimId) {
		Aim aim = aimAccess.requireStarted(email, aimId);
		historyService.catchUpMissedDays(aim);
		DailyTask task = studySupport.requirePendingTask(aim.getId());
		task.startSession();
		return studySupport.toToday(task);
	}

	@Transactional
	public TodayStudyResponse stopSession(String email, UUID aimId) {
		aimAccess.requireStarted(email, aimId);
		DailyTask task = studySupport.requirePendingTask(aimId);
		task.stopSession();
		return studySupport.toToday(task);
	}

	@Transactional
	public TodayStudyResponse finishSession(String email, UUID aimId) {
		aimAccess.requireStarted(email, aimId);
		DailyTask task = studySupport.requirePendingTask(aimId);
		task.finishSession();
		return studySupport.toToday(task);
	}
}
