package com.learningtracker.api;

import jakarta.validation.constraints.NotBlank;

public record NoteRequest(@NotBlank String text) {
}
