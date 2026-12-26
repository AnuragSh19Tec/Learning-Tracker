package com.learningtracker.api;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.learningtracker.error.AppException;
import com.learningtracker.error.ErrorKind;

@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(AppException.class)
	public ResponseEntity<MessageResponse> handleApp(AppException exception) {
		return ResponseEntity.status(statusOf(exception.kind())).body(new MessageResponse(exception.getMessage()));
	}

	@ExceptionHandler(ResponseStatusException.class)
	public ResponseEntity<MessageResponse> handleStatus(ResponseStatusException exception) {
		String message = exception.getReason() == null ? "Request failed" : exception.getReason();
		return ResponseEntity.status(exception.getStatusCode()).body(new MessageResponse(message));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<MessageResponse> handleValidation(MethodArgumentNotValidException exception) {
		String message = exception.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + " " + error.getDefaultMessage())
				.collect(Collectors.joining(", "));
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new MessageResponse(message));
	}

	private HttpStatus statusOf(ErrorKind kind) {
		return switch (kind) {
			case BAD_REQUEST -> HttpStatus.BAD_REQUEST;
			case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
			case NOT_FOUND -> HttpStatus.NOT_FOUND;
			case CONFLICT -> HttpStatus.CONFLICT;
			case INTERNAL -> HttpStatus.INTERNAL_SERVER_ERROR;
		};
	}
}
