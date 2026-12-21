package com.learningtracker.notification;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WhatsAppNotificationService implements INotificationService {

	private static final Logger log = LoggerFactory.getLogger(WhatsAppNotificationService.class);

	private final NotificationLog notificationLog;

	public WhatsAppNotificationService(NotificationLog notificationLog) {
		this.notificationLog = notificationLog;
	}

	@Override
	public String channel() {
		return "whatsapp";
	}

	@Override
	public void send(NotificationMessage message) {
		String line = message.progressLine() == null || message.progressLine().isBlank()
				? message.text()
				: message.progressLine();
		String url = shareUrl(line);
		log.info("WHATSAPP {} share link: {}", message.type(), url);
		notificationLog.record(message.aimId(), channel(), message.type(), url);
	}

	public String shareUrl(String progressLine) {
		String encoded = URLEncoder.encode(progressLine, StandardCharsets.UTF_8).replace("+", "%20");
		return "https://wa.me/?text=" + encoded;
	}
}
