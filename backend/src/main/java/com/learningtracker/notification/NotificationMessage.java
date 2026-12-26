package com.learningtracker.notification;

import java.util.UUID;

public record NotificationMessage(
		UUID aimId,
		String recipientEmail,
		NotificationType type,
		String text,
		String progressLine) {
}
