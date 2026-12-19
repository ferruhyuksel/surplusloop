package com.surplusloop.notification.application;

import com.surplusloop.common.PageResponse;
import com.surplusloop.contracts.notification.NotificationPublisher;
import com.surplusloop.notification.api.dto.NotificationResponse;

public interface NotificationService extends NotificationPublisher {


    PageResponse<NotificationResponse> listMine(boolean unreadOnly, int page, int size);
    long unreadCount();
    NotificationResponse markRead(Long id);
    int markAllRead();
}
