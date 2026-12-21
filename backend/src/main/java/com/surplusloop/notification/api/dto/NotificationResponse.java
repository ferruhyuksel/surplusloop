package com.surplusloop.notification.api.dto;

import com.surplusloop.contracts.notification.NotificationType;
import com.surplusloop.notification.domain.Notification;

import java.time.Instant;

public record NotificationResponse(Long id, NotificationType type, String title, String message,
                                   String link, boolean read, Instant createdAt) {
    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getType(), n.getTitle(), n.getMessage(),
                n.getLink(), n.isRead(), n.getCreatedAt());
    }
}
