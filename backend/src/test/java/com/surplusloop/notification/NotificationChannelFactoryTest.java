package com.surplusloop.notification;

import com.surplusloop.contracts.notification.NotificationType;
import com.surplusloop.notification.application.EmailNotificationChannel;
import com.surplusloop.notification.application.InAppNotificationChannel;
import com.surplusloop.notification.application.NotificationChannelFactory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

/** TC-NTF-01..03 — Factory: türe ve ayara göre kanal seçimi. */
class NotificationChannelFactoryTest {

    private final InAppNotificationChannel inApp = mock(InAppNotificationChannel.class);
    private final EmailNotificationChannel email = mock(EmailNotificationChannel.class);

    @Test
    void inAppAlwaysPresent() {
        var factory = new NotificationChannelFactory(inApp, email, false);
        for (NotificationType t : NotificationType.values()) {
            assertThat(factory.channelsFor(t)).contains(inApp);
        }
    }

    @Test
    void emailDisabledMeansOnlyInApp() {
        var factory = new NotificationChannelFactory(inApp, email, false);
        assertThat(factory.channelsFor(NotificationType.LISTING_MATCH)).containsExactly(inApp);
    }

    @Test
    void emailEnabledAddsEmailOnlyForImportantTypes() {
        var factory = new NotificationChannelFactory(inApp, email, true);
        assertThat(factory.channelsFor(NotificationType.LISTING_MATCH)).containsExactly(inApp, email);
        assertThat(factory.channelsFor(NotificationType.TRANSACTION_COMPLETED)).containsExactly(inApp, email);
        assertThat(factory.channelsFor(NotificationType.RESERVATION_CREATED)).containsExactly(inApp);
    }
}
