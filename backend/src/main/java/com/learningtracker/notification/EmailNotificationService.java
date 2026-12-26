package com.learningtracker.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService implements INotificationService {

	private static final Logger log = LoggerFactory.getLogger(EmailNotificationService.class);

	private final NotificationLog notificationLog;
	private final boolean enabled;
	private final String from;

	public EmailNotificationService(
			NotificationLog notificationLog,
			@Value("${app.mail.enabled:false}") boolean enabled,
			@Value("${app.mail.from:}") String from) {
		this.notificationLog = notificationLog;
		this.enabled = enabled;
		this.from = from;
	}

	@Override
	public String channel() {
		return "email";
	}

	@Override
	public void send(NotificationMessage message) {
		if (!enabled || from == null || from.isBlank()) {
			String text = "Email skipped because no email account is configured. " + message.text();
			log.info("EMAIL skipped for {}: {}", message.recipientEmail(), message.text());
			notificationLog.record(message.aimId(), channel(), message.type(), text);
			return;
		}
		log.info("EMAIL {} from {} to {}: {}", message.type(), from, message.recipientEmail(), message.text());
		notificationLog.record(message.aimId(), channel(), message.type(), message.text());
	}
}
