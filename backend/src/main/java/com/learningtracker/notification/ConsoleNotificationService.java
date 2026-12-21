package com.learningtracker.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ConsoleNotificationService implements INotificationService {

	private static final Logger log = LoggerFactory.getLogger(ConsoleNotificationService.class);

	private final NotificationLog notificationLog;

	public ConsoleNotificationService(NotificationLog notificationLog) {
		this.notificationLog = notificationLog;
	}

	@Override
	public String channel() {
		return "console";
	}

	@Override
	public void send(NotificationMessage message) {
		log.info("CONSOLE {} for {}: {}", message.type(), message.recipientEmail(), message.text());
		notificationLog.record(message.aimId(), channel(), message.type(), message.text());
	}
}
