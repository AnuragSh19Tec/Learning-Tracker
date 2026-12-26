package com.learningtracker.service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.learningtracker.domain.Aim;
import com.learningtracker.domain.DailyTask;
import com.learningtracker.notification.INotificationService;
import com.learningtracker.notification.NotificationLog;
import com.learningtracker.notification.NotificationMessage;
import com.learningtracker.notification.NotificationType;

@Service
public class StudyNotificationService {

	private final List<INotificationService> channels;
	private final NotificationLog notificationLog;
	private final Set<String> sentToday = ConcurrentHashMap.newKeySet();

	public StudyNotificationService(
			List<INotificationService> channels,
			NotificationLog notificationLog) {
		this.channels = channels;
		this.notificationLog = notificationLog;
	}

	public void remind(String email, Aim aim, DailyTask pending) {
		if (pending != null) {
			sendOnce(email, aim, NotificationType.DAILY_STUDY_REMINDER,
					"Daily study reminder: " + pending.getTopicTitle() + " is waiting. " + pending.getTaskText() + ".");
			if (pending.isRepeatDay()) {
				sendOnce(email, aim, NotificationType.REPEAT_TOPIC_ALERT,
						"Repeat-topic alert: " + pending.getTopicTitle() + " stays next until it advances.");
			}
		}
		int daysLeft = (int) ChronoUnit.DAYS.between(LocalDate.now(), aim.getEndDate());
		if (daysLeft <= 3) {
			sendOnce(email, aim, NotificationType.AIM_ENDING_SOON,
					"Aim ending within 3 days: " + aim.getTitle() + " ends on " + aim.getEndDate() + ".");
		}
	}

	public void progressReady(String email, Aim aim, String progressLine) {
		NotificationMessage message = new NotificationMessage(
				aim.getId(),
				email,
				NotificationType.DAILY_PROGRESS_LINE_READY,
				"Daily progress line ready: " + progressLine,
				progressLine);
		for (INotificationService channel : channels) {
			channel.send(message);
		}
	}

	public List<NotificationLog.LoggedNotification> recent(UUID aimId) {
		return notificationLog.forAim(aimId);
	}

	private void sendOnce(String email, Aim aim, NotificationType type, String text) {
		String key = aim.getId() + "|" + type.name() + "|" + LocalDate.now();
		if (!sentToday.add(key)) {
			return;
		}
		NotificationMessage message = new NotificationMessage(aim.getId(), email, type, text, null);
		for (INotificationService channel : channels) {
			channel.send(message);
		}
	}
}
