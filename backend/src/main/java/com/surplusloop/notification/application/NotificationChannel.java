package com.surplusloop.notification.application;

import com.surplusloop.notification.domain.NotificationMessage;

/** Factory deseninin ürün arayüzü: bir bildirimi bir kanala iletir. */
public interface NotificationChannel {
    void send(NotificationMessage message);
}
