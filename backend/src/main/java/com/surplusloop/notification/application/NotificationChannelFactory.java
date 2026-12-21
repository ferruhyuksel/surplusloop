package com.surplusloop.notification.application;

import com.surplusloop.contracts.notification.NotificationType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Factory: bildirim türüne göre hangi kanalların kullanılacağını seçer.
 * Uygulama içi kanal her zaman; e-posta yalnızca önemli türlerde ve ayar açıksa.
 */
@Component
public class NotificationChannelFactory {

    static final Set<NotificationType> EMAIL_TYPES = EnumSet.of(
            NotificationType.LISTING_MATCH, NotificationType.RESERVATION_ACCEPTED,
            NotificationType.AGREEMENT_PROPOSED, NotificationType.AGREEMENT_CONFIRMED,
            NotificationType.TRANSACTION_COMPLETED, NotificationType.ACCOUNT_SUSPENDED);

    private final InAppNotificationChannel inApp;
    private final EmailNotificationChannel email;
    private final boolean emailEnabled;

    public NotificationChannelFactory(InAppNotificationChannel inApp, EmailNotificationChannel email,
                                      @Value("${surplusloop.notification.email-enabled:false}") boolean emailEnabled) {
        this.inApp = inApp;
        this.email = email;
        this.emailEnabled = emailEnabled;
    }

    public List<NotificationChannel> channelsFor(NotificationType type) {
        List<NotificationChannel> channels = new ArrayList<>();
        channels.add(inApp);
        if (emailEnabled && EMAIL_TYPES.contains(type)) channels.add(email);
        return channels;
    }
}
