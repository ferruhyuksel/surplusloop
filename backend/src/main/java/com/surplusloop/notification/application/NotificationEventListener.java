package com.surplusloop.notification.application;

import com.surplusloop.contracts.events.*;
import com.surplusloop.contracts.notification.NotificationType;
import com.surplusloop.notification.application.NotificationMessageTemplates.Text;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Observer: diğer modüllerin domain event'lerini dinler ve doğru alıcıya bildirim üretir.
 * AFTER_COMMIT: yayıncının işlemi geri alınırsa bildirim gitmez. fallbackExecution: işlem dışı yayında da çalışır (testler).
 * Bildirim hatası asıl işlemi bozmaz.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notifications;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(ReservationCreatedEvent e) {
        Text t = NotificationMessageTemplates.reservationCreated(e.quantityTon());
        send(e.sellerId(), NotificationType.RESERVATION_CREATED, t, "/my/incoming-reservations", "RSV_CREATED:" + e.reservationId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(ReservationAcceptedEvent e) {
        send(e.buyerId(), NotificationType.RESERVATION_ACCEPTED, NotificationMessageTemplates.reservationAccepted(),
                "/my/reservations", "RSV_ACCEPTED:" + e.reservationId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(ReservationRejectedEvent e) {
        send(e.buyerId(), NotificationType.RESERVATION_REJECTED, NotificationMessageTemplates.reservationRejected(e.reason()),
                "/my/reservations", "RSV_REJECTED:" + e.reservationId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(ReservationCancelledEvent e) {
        send(e.notifyUserId(), NotificationType.RESERVATION_CANCELLED, NotificationMessageTemplates.reservationCancelled(e.reason()),
                "/listings/" + e.listingId(), "RSV_CANCELLED:" + e.reservationId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(ReservationExpiredEvent e) {
        Text t = NotificationMessageTemplates.reservationExpired();
        send(e.buyerId(), NotificationType.RESERVATION_EXPIRED, t, "/my/reservations", "RSV_EXPIRED:" + e.reservationId() + ":B");
        send(e.sellerId(), NotificationType.RESERVATION_EXPIRED, t, "/my/incoming-reservations", "RSV_EXPIRED:" + e.reservationId() + ":S");
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(AgreementProposedEvent e) {
        send(e.buyerId(), NotificationType.AGREEMENT_PROPOSED, NotificationMessageTemplates.agreementProposed(),
                "/agreements/" + e.agreementId(), "AGR_PROPOSED:" + e.agreementId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(AgreementConfirmedEvent e) {
        send(e.sellerId(), NotificationType.AGREEMENT_CONFIRMED, NotificationMessageTemplates.agreementConfirmed(),
                "/agreements/" + e.agreementId(), "AGR_CONFIRMED:" + e.agreementId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(DeliveryScheduledEvent e) {
        send(e.buyerId(), NotificationType.DELIVERY_SCHEDULED, NotificationMessageTemplates.deliveryScheduled(e.scheduledDate()),
                "/agreements/" + e.agreementId(), "DLV_SCHEDULED:" + e.agreementId() + ":" + e.scheduledDate());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(DeliveryRecordedEvent e) {
        send(e.buyerId(), NotificationType.DELIVERY_RECORDED, NotificationMessageTemplates.deliveryRecorded(),
                "/agreements/" + e.agreementId(), "DLV_RECORDED:" + e.agreementId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(TransactionCompletedEvent e) {
        Text t = NotificationMessageTemplates.transactionCompleted();
        String link = "/agreements/" + e.agreementId();
        send(e.buyerId(), NotificationType.TRANSACTION_COMPLETED, t, link, "TXN_COMPLETED:" + e.agreementId() + ":B");
        send(e.sellerId(), NotificationType.TRANSACTION_COMPLETED, t, link, "TXN_COMPLETED:" + e.agreementId() + ":S");
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(TransactionCancelledEvent e) {
        send(e.notifyUserId(), NotificationType.TRANSACTION_CANCELLED, NotificationMessageTemplates.transactionCancelled(e.reason()),
                "/agreements/" + e.agreementId(), "TXN_CANCELLED:" + e.agreementId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void on(UserSuspendedEvent e) {
        send(e.userId(), NotificationType.ACCOUNT_SUSPENDED, NotificationMessageTemplates.accountSuspended(),
                "/profile", "ACCOUNT_SUSPENDED:" + e.userId() + ":" + System.currentTimeMillis());
    }

    private void send(Long recipientId, NotificationType type, Text text, String link, String refKey) {
        if (recipientId == null) return;
        try {
            notifications.notify(recipientId, type, text.title(), text.message(), link, refKey);
        } catch (RuntimeException ex) {
            log.warn("Bildirim üretilemedi (type={}, recipient={}): {}", type, recipientId, ex.toString());
        }
    }
}
