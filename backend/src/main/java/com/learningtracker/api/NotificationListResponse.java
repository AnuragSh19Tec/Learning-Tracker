package com.learningtracker.api;

import java.util.List;

public record NotificationListResponse(List<NotificationItemResponse> notifications) {
}
