package com.learningtracker.api;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.learningtracker.service.AimService;
import com.learningtracker.service.HistoryService;
import com.learningtracker.service.PlanService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/aims")
public class AimController {

	private final AimService aimService;
	private final HistoryService historyService;
	private final PlanService planService;

	public AimController(AimService aimService, HistoryService historyService, PlanService planService) {
		this.aimService = aimService;
		this.historyService = historyService;
		this.planService = planService;
	}

	@PostMapping("/worked-week")
	public ActiveAimResponse seedWorkedWeek(Authentication authentication) {
		return historyService.seedWorkedWeek(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public AimCreatedResponse create(Authentication authentication, @Valid @RequestBody CreateAimRequest request) {
		return aimService.create(authentication.getName(), request);
	}

	@GetMapping
	public java.util.List<ActiveAimResponse> list(Authentication authentication) {
		return aimService.list(authentication.getName());
	}

	@GetMapping("/active")
	public ActiveAimResponse active(Authentication authentication) {
		return aimService.active(authentication.getName());
	}

	@PutMapping("/{aimId}")
	public ActiveAimResponse update(
			Authentication authentication,
			@PathVariable UUID aimId,
			@Valid @RequestBody UpdateAimRequest request) {
		return aimService.update(authentication.getName(), aimId, request);
	}

	@PostMapping("/{aimId}/archive")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void archive(Authentication authentication, @PathVariable UUID aimId) {
		aimService.archive(authentication.getName(), aimId);
	}

	@PostMapping("/{aimId}/plan")
	public PlanResponse generate(Authentication authentication, @PathVariable UUID aimId) {
		return aimService.generatePlan(authentication.getName(), aimId);
	}

	@GetMapping("/{aimId}/plan")
	public PlanResponse plan(Authentication authentication, @PathVariable UUID aimId) {
		return aimService.getPlan(authentication.getName(), aimId);
	}

	@PutMapping("/{aimId}/plan")
	public PlanResponse savePlan(
			Authentication authentication,
			@PathVariable UUID aimId,
			@Valid @RequestBody PlanRequest request) {
		return aimService.savePlan(authentication.getName(), aimId, request);
	}

	@PostMapping("/{aimId}/plan/confirm")
	public ActiveAimResponse confirm(
			Authentication authentication,
			@PathVariable UUID aimId,
			@RequestBody(required = false) PlanRequest request) {
		return aimService.confirmPlan(authentication.getName(), aimId, request);
	}

	@PutMapping("/{aimId}/plan/remaining")
	public PlanResponse remaining(
			Authentication authentication,
			@PathVariable UUID aimId,
			@Valid @RequestBody RemainingPlanRequest request) {
		return planService.remaining(authentication.getName(), aimId, request);
	}

	@PostMapping("/{aimId}/plan/topics/{topicId}/split")
	public PlanResponse split(
			Authentication authentication,
			@PathVariable UUID aimId,
			@PathVariable UUID topicId,
			@Valid @RequestBody SplitTopicRequest request) {
		return planService.split(authentication.getName(), aimId, topicId, request);
	}
}
