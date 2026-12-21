package com.learningtracker.api;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learningtracker.service.HistoryService;

@RestController
@RequestMapping("/api/aims/{aimId}")
public class HistoryController {

	private final HistoryService historyService;

	public HistoryController(HistoryService historyService) {
		this.historyService = historyService;
	}

	@GetMapping("/dashboard")
	public DashboardResponse dashboard(Authentication authentication, @PathVariable UUID aimId) {
		return historyService.dashboard(authentication.getName(), aimId);
	}

	@GetMapping("/calendar")
	public CalendarResponse calendar(Authentication authentication, @PathVariable UUID aimId) {
		return historyService.calendar(authentication.getName(), aimId);
	}
}
