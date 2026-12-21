package com.learningtracker.notification;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.stereotype.Component;

@Component
public class NotificationLog {

	private final Map<UUID, List<LoggedNotification>> byAim = new ConcurrentHashMap<>();

	public void record(UUID aimId, String channel, NotificationType type, String text) {
		byAim.computeIfAbsent(aimId, key -> new CopyOnWriteArrayList<>())
				.add(new LoggedNotification(channel, type.name(), text, Instant.now()));
	}

	public List<LoggedNotification> forAim(UUID aimId) {
		return new ArrayList<>(byAim.getOrDefault(aimId, List.of()));
	}

	public record LoggedNotification(String channel, String type, String text, Instant createdAt) {
	}
}
