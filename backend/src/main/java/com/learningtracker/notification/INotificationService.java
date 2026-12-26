package com.learningtracker.notification;

public interface INotificationService {

	String channel();

	void send(NotificationMessage message);
}
