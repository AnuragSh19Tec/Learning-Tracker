package com.learningtracker.api;

import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.learningtracker.service.NoteService;
import com.learningtracker.service.QuizService;
import com.learningtracker.service.StudyProgressService;
import com.learningtracker.service.StudySessionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/aims/{aimId}/today")
public class TodayController {

	private final StudySessionService studySessionService;
	private final QuizService quizService;
	private final NoteService noteService;
	private final StudyProgressService studyProgressService;

	public TodayController(
			StudySessionService studySessionService,
			QuizService quizService,
			NoteService noteService,
			StudyProgressService studyProgressService) {
		this.studySessionService = studySessionService;
		this.quizService = quizService;
		this.noteService = noteService;
		this.studyProgressService = studyProgressService;
	}

	@GetMapping
	public TodayStudyResponse today(Authentication authentication, @PathVariable UUID aimId) {
		return studySessionService.today(authentication.getName(), aimId);
	}

	@PostMapping("/session/start")
	public TodayStudyResponse startSession(Authentication authentication, @PathVariable UUID aimId) {
		return studySessionService.startSession(authentication.getName(), aimId);
	}

	@PostMapping("/session/stop")
	public TodayStudyResponse stopSession(Authentication authentication, @PathVariable UUID aimId) {
		return studySessionService.stopSession(authentication.getName(), aimId);
	}

	@PostMapping("/session/finish")
	public TodayStudyResponse finishSession(Authentication authentication, @PathVariable UUID aimId) {
		return studySessionService.finishSession(authentication.getName(), aimId);
	}

	@GetMapping("/quiz")
	public QuizResponse quiz(Authentication authentication, @PathVariable UUID aimId) {
		return quizService.quiz(authentication.getName(), aimId);
	}

	@PostMapping("/quiz")
	public QuizResultResponse submitQuiz(
			Authentication authentication,
			@PathVariable UUID aimId,
			@Valid @RequestBody QuizSubmitRequest request) {
		return quizService.submitQuiz(authentication.getName(), aimId, request);
	}

	@PostMapping("/quiz/retry")
	public QuizResponse retryQuiz(Authentication authentication, @PathVariable UUID aimId) {
		return quizService.retryQuiz(authentication.getName(), aimId);
	}

	@PostMapping("/note")
	public NoteResponse submitNote(
			Authentication authentication,
			@PathVariable UUID aimId,
			@Valid @RequestBody NoteRequest request) {
		return noteService.submitNote(authentication.getName(), aimId, request);
	}

	@GetMapping("/progress")
	public ProgressResponse progress(Authentication authentication, @PathVariable UUID aimId) {
		return studyProgressService.progress(authentication.getName(), aimId);
	}
}
