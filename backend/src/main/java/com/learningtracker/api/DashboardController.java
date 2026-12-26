package com.learningtracker.api;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learningtracker.service.HistoryService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

	private final HistoryService historyService;

	public DashboardController(HistoryService historyService) {
		this.historyService = historyService;
	}

	@GetMapping
	public List<GoalOverviewResponse> overview(Authentication authentication) {
		return historyService.overviews(authentication.getName());
	}
}
