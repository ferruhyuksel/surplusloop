package com.surplusloop.notification.application;

import com.surplusloop.notification.domain.Notification;
import com.surplusloop.notification.domain.NotificationMessage;
import com.surplusloop.notification.infrastructure.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Bildirimi veritabanına yazar (zil ve bildirim sayfası bunu okur).
 * REQUIRES_NEW: AFTER_COMMIT dinleyicilerinden çağrıldığında eski (bitmiş) işleme katılıp kaydın kaybolmasını önler.
 */
@Component
@RequiredArgsConstructor
public class InAppNotificationChannel implements NotificationChannel {

    static final int TITLE_MAX = 150;
    static final int MESSAGE_MAX = 500;

    private final NotificationRepository repository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void send(NotificationMessage m) {
        Notification n = new Notification();
        n.setRecipientId(m.recipientId());
        n.setType(m.type());
        n.setTitle(cut(m.title(), TITLE_MAX));
        n.setMessage(cut(m.message(), MESSAGE_MAX));
        n.setLink(m.link());
        n.setRefKey(m.refKey());
        repository.save(n);
    }

    private static String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
