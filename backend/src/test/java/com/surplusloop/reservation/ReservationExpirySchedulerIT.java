package com.surplusloop.reservation;

import com.surplusloop.contracts.events.ReservationExpiredEvent;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.reservation.application.ReservationExpiryScheduler;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TC-RSV-19..20 — Süresi dolan PENDING ve ACCEPTED rezervasyonların zamanlayıcı ile düşürülmesi.
 */
@Sql("/sql/emircan/reservation-fixture.sql")
@RecordApplicationEvents
class ReservationExpirySchedulerIT extends AbstractIntegrationTest {

    @Autowired ReservationExpiryScheduler scheduler;
    @Autowired StockService stockService;
    @Autowired ApplicationEvents applicationEvents;

    @Test
    void expiredPendingAndAcceptedAreReleasedAuditedAsSystemAndEmitEvents() {
        // 451 (PENDING, 2t, ilan 402) ve 452 (ACCEPTED, 3t, ilan 403) sürelerini geçmişe çek
        jdbc.update("UPDATE reservations SET expires_at = now() - interval '5 minutes' WHERE id IN (451, 452)");

        int expired = scheduler.expireDueReservations();
        assertThat(expired).isEqualTo(2);

        assertThat(jdbc.queryForObject("SELECT status FROM reservations WHERE id = 451", String.class))
                .isEqualTo("EXPIRED");
        assertThat(jdbc.queryForObject("SELECT status FROM reservations WHERE id = 452", String.class))
                .isEqualTo("EXPIRED");

        // Stoklar iade edilmiş olmalı
        StockSnapshot stock402 = stockService.get(402L);
        assertThat(stock402.reservedTon()).isEqualByComparingTo("0.000");
        assertThat(stock402.availableTon()).isEqualByComparingTo("5.000");

        StockSnapshot stock403 = stockService.get(403L);
        assertThat(stock403.reservedTon()).isEqualByComparingTo("0.000");
        assertThat(stock403.soldTon()).isEqualByComparingTo("3.000");
        assertThat(stock403.availableTon()).isEqualByComparingTo("3.000");

        // Audit kayıtları SYSTEM (actor_user_id IS NULL) olarak yazılmış olmalı
        Integer systemAuditCount = jdbc.queryForObject(
                "SELECT count(*) FROM status_history WHERE entity_type = 'RESERVATION' AND to_status = 'EXPIRED' AND actor_user_id IS NULL",
                Integer.class);
        assertThat(systemAuditCount).isEqualTo(2);

        // ReservationExpiredEvent her iki rezervasyon için yayınlanmış olmalı
        assertThat(applicationEvents.stream(ReservationExpiredEvent.class).count()).isEqualTo(2);
    }

    @Test
    void nonExpiredReservationsRemainUntouched() {
        int expired = scheduler.expireDueReservations();
        assertThat(expired).isZero();
        assertThat(jdbc.queryForObject("SELECT status FROM reservations WHERE id = 451", String.class))
                .isEqualTo("PENDING");
        assertThat(jdbc.queryForObject("SELECT status FROM reservations WHERE id = 452", String.class))
                .isEqualTo("ACCEPTED");
    }
}
