package com.learningtracker.api;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learningtracker.service.HistoryService;
import com.learningtracker.service.StudyProgressService;

@RestController
@RequestMapping("/api/aims/{aimId}")
public class HistoryController {

	private final HistoryService historyService;
	private final StudyProgressService studyProgressService;

	public HistoryController(HistoryService historyService, StudyProgressService studyProgressService) {
		this.historyService = historyService;
		this.studyProgressService = studyProgressService;
	}

	@GetMapping("/dashboard")
	public DashboardResponse dashboard(Authentication authentication, @PathVariable UUID aimId) {
		return historyService.dashboard(authentication.getName(), aimId);
	}

	@GetMapping("/calendar")
	public CalendarResponse calendar(Authentication authentication, @PathVariable UUID aimId) {
		return historyService.calendar(authentication.getName(), aimId);
	}

	@GetMapping("/progress-share")
	public ProgressShareResponse progressShare(Authentication authentication, @PathVariable UUID aimId) {
		return studyProgressService.share(authentication.getName(), aimId);
	}

	@GetMapping("/notifications")
	public NotificationListResponse notifications(Authentication authentication, @PathVariable UUID aimId) {
		return studyProgressService.notifications(authentication.getName(), aimId);
	}
}
