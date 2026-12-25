package com.learningtracker.api;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learningtracker.service.StudyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/aims/{aimId}/today")
public class TodayController {

	private final StudyService studyService;

	public TodayController(StudyService studyService) {
		this.studyService = studyService;
	}

	@GetMapping
	public TodayStudyResponse today(Authentication authentication, @PathVariable UUID aimId) {
		return studyService.today(authentication.getName(), aimId);
	}

	@PostMapping("/session/start")
	public TodayStudyResponse startSession(Authentication authentication, @PathVariable UUID aimId) {
		return studyService.startSession(authentication.getName(), aimId);
	}

	@PostMapping("/session/stop")
	public TodayStudyResponse stopSession(Authentication authentication, @PathVariable UUID aimId) {
		return studyService.stopSession(authentication.getName(), aimId);
	}

	@PostMapping("/session/finish")
	public TodayStudyResponse finishSession(Authentication authentication, @PathVariable UUID aimId) {
		return studyService.finishSession(authentication.getName(), aimId);
	}

	@GetMapping("/quiz")
	public QuizResponse quiz(Authentication authentication, @PathVariable UUID aimId) {
		return studyService.quiz(authentication.getName(), aimId);
	}

	@PostMapping("/quiz")
	public QuizResultResponse submitQuiz(
			Authentication authentication,
			@PathVariable UUID aimId,
			@Valid @RequestBody QuizSubmitRequest request) {
		return studyService.submitQuiz(authentication.getName(), aimId, request);
	}

	@PostMapping("/quiz/retry")
	public QuizResponse retryQuiz(Authentication authentication, @PathVariable UUID aimId) {
		return studyService.retryQuiz(authentication.getName(), aimId);
	}

	@PostMapping("/note")
	public NoteResponse submitNote(
			Authentication authentication,
			@PathVariable UUID aimId,
			@Valid @RequestBody NoteRequest request) {
		return studyService.submitNote(authentication.getName(), aimId, request);
	}

	@GetMapping("/progress")
	public ProgressResponse progress(Authentication authentication, @PathVariable UUID aimId) {
		return studyService.progress(authentication.getName(), aimId);
	}
}
