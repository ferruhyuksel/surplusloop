package com.surplusloop.notification;

import com.surplusloop.contracts.events.*;
import com.surplusloop.contracts.notification.NotificationType;
import com.surplusloop.notification.application.NotificationEventListener;
import com.surplusloop.notification.application.NotificationService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/** TC-NTF-04..12 — her event doğru alıcıya doğru türde bildirim üretir. */
class NotificationEventListenerTest {

    private final NotificationService service = mock(NotificationService.class);
    private final NotificationEventListener listener = new NotificationEventListener(service);

    private void verifySent(long recipient, NotificationType type, int times) {
        verify(service, times(times)).notify(eq(recipient), eq(type), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void reservationCreatedGoesToSeller() {
        listener.on(new ReservationCreatedEvent(1L, 10L, 4L, 2L, new BigDecimal("3.000")));
        verifySent(2, NotificationType.RESERVATION_CREATED, 1);
        verifyNoMoreInteractions(service);
    }

    @Test
    void reservationAcceptedAndRejectedGoToBuyer() {
        listener.on(new ReservationAcceptedEvent(1L, 10L, 4L, 2L));
        listener.on(new ReservationRejectedEvent(2L, 10L, 5L, "Stok yetersiz"));
        verifySent(4, NotificationType.RESERVATION_ACCEPTED, 1);
        verifySent(5, NotificationType.RESERVATION_REJECTED, 1);
    }

    @Test
    void cancelledGoesToNotifyUserOnly() {
        listener.on(new ReservationCancelledEvent(1L, 10L, 4L, 2L, "Vazgeçti"));
        verifySent(2, NotificationType.RESERVATION_CANCELLED, 1);
        verifyNoMoreInteractions(service);
    }

    @Test
    void expiredGoesToBothParties() {
        listener.on(new ReservationExpiredEvent(1L, 10L, 4L, 2L));
        verifySent(4, NotificationType.RESERVATION_EXPIRED, 1);
        verifySent(2, NotificationType.RESERVATION_EXPIRED, 1);
    }

    @Test
    void agreementEventsGoToCounterparty() {
        listener.on(new AgreementProposedEvent(7L, 2L, 4L));   // satıcı önerdi → alıcıya
        listener.on(new AgreementConfirmedEvent(7L, 2L, 4L));  // alıcı onayladı → satıcıya
        verifySent(4, NotificationType.AGREEMENT_PROPOSED, 1);
        verifySent(2, NotificationType.AGREEMENT_CONFIRMED, 1);
    }

    @Test
    void deliveryEventsGoToBuyer() {
        listener.on(new DeliveryScheduledEvent(7L, 4L, LocalDate.of(2027, 1, 5)));
        listener.on(new DeliveryRecordedEvent(7L, 4L));
        verifySent(4, NotificationType.DELIVERY_SCHEDULED, 1);
        verifySent(4, NotificationType.DELIVERY_RECORDED, 1);
    }

    @Test
    void completedGoesToBothAndCancelledToNotifyUser() {
        listener.on(new TransactionCompletedEvent(7L, 2L, 4L));
        listener.on(new TransactionCancelledEvent(8L, 2L, 4L, "Hatalı fiyat"));
        verifySent(2, NotificationType.TRANSACTION_COMPLETED, 1);
        verifySent(4, NotificationType.TRANSACTION_COMPLETED, 1);
        verifySent(4, NotificationType.TRANSACTION_CANCELLED, 1);
    }

    @Test
    void userSuspendedNotifiesThatUser() {
        listener.on(new UserSuspendedEvent(9L));
        verifySent(9, NotificationType.ACCOUNT_SUSPENDED, 1);
    }

    @Test
    void serviceFailureDoesNotPropagate() {
        when(service.notify(anyLong(), any(), anyString(), anyString(), anyString(), anyString()))
                .thenThrow(new RuntimeException("db down"));
        listener.on(new ReservationAcceptedEvent(1L, 10L, 4L, 2L)); // fırlatmamalı
    }
}
