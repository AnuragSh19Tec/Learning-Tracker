package com.learningtracker.api;

import java.util.UUID;

public record MeResponse(UUID id, String name, String email) {
}
