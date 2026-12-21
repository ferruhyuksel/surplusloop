package com.surplusloop.notification.domain;

import com.surplusloop.contracts.notification.NotificationType;

/** Kanallara iletilen, kanaldan bağımsız bildirim içeriği. */
public record NotificationMessage(Long recipientId, NotificationType type, String title,
                                  String message, String link, String refKey) {}
