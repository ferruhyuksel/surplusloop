package com.surplusloop.notification;

import com.surplusloop.contracts.events.ReservationCreatedEvent;
import com.surplusloop.contracts.events.TransactionCompletedEvent;
import com.surplusloop.contracts.events.UserSuspendedEvent;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/** TC-NTF-18..23 — event yayınlanınca bildirim DB'ye yazılır; tekrar ve rollback senaryoları. */
@Sql("/sql/polat/search-fixture.sql")
class NotificationFlowIT extends AbstractIntegrationTest {

    @Autowired ApplicationEventPublisher publisher;
    @Autowired TransactionTemplate tx;

    private int count(long recipient, String type) {
        return jdbc.queryForObject("SELECT count(*) FROM notifications WHERE recipient_id = ? AND type = ?",
                Integer.class, recipient, type);
    }

    @Test
    void reservationCreatedEventCreatesNotificationForSeller() {
        publisher.publishEvent(new ReservationCreatedEvent(900L, 301L, 303L, 301L, new BigDecimal("3.000")));
        assertThat(count(301, "RESERVATION_CREATED")).isEqualTo(1);
        assertThat(count(303, "RESERVATION_CREATED")).isZero();
    }

    @Test
    void sameEventTwiceDoesNotDuplicate() {
        var event = new ReservationCreatedEvent(901L, 301L, 303L, 301L, BigDecimal.ONE);
        publisher.publishEvent(event);
        publisher.publishEvent(event);
        assertThat(count(301, "RESERVATION_CREATED")).isEqualTo(1);
    }

    @Test
    void completedTransactionNotifiesBothParties() {
        publisher.publishEvent(new TransactionCompletedEvent(902L, 301L, 303L));
        assertThat(count(301, "TRANSACTION_COMPLETED")).isEqualTo(1);
        assertThat(count(303, "TRANSACTION_COMPLETED")).isEqualTo(1);
    }

    @Test
    void suspendedUserGetsAccountNotification() {
        publisher.publishEvent(new UserSuspendedEvent(303L));
        assertThat(count(303, "ACCOUNT_SUSPENDED")).isEqualTo(1);
    }

    @Test
    void rolledBackPublisherTransactionProducesNoNotification() {
        tx.executeWithoutResult(status -> {
            publisher.publishEvent(new ReservationCreatedEvent(903L, 301L, 303L, 301L, BigDecimal.ONE));
            status.setRollbackOnly();
        });
        assertThat(count(301, "RESERVATION_CREATED")).isZero();
    }

    @Test
    void committedPublisherTransactionProducesNotification() {
        tx.executeWithoutResult(status ->
                publisher.publishEvent(new ReservationCreatedEvent(904L, 301L, 303L, 301L, BigDecimal.ONE)));
        assertThat(count(301, "RESERVATION_CREATED")).isEqualTo(1);
    }
}
