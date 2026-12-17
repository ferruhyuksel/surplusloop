package com.surplusloop.reservation;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.contracts.events.ListingSoldOutEvent;
import com.surplusloop.contracts.reservation.ReservationLifecycleService;
import com.surplusloop.contracts.reservation.ReservationSummary;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TC-RSV-21..23 — {@link ReservationLifecycleService} kontrat entegrasyon testleri
 * ({@code Propagation.MANDATORY}, stok dönüşümü, {@code ListingSoldOutEvent}, taraf kontrolü).
 */
@Sql("/sql/emircan/reservation-fixture.sql")
@RecordApplicationEvents
class ReservationLifecycleIT extends AbstractIntegrationTest {

    @Autowired ReservationLifecycleService lifecycleService;
    @Autowired StockService stockService;
    @Autowired TransactionTemplate tx;
    @Autowired ApplicationEvents applicationEvents;

    @Test
    void getAcceptedForAgreementReturnsSummaryAndRejectsPendingOrExpired() {
        ReservationSummary summary = lifecycleService.getAcceptedForAgreement(452L);
        assertThat(summary.id()).isEqualTo(452L);
        assertThat(summary.status()).isEqualTo("ACCEPTED");
        assertThat(summary.quantityTon()).isEqualByComparingTo("3.000");

        // 451 PENDING -> 409 RESERVATION_NOT_ACCEPTED
        assertThatThrownBy(() -> lifecycleService.getAcceptedForAgreement(451L))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("RESERVATION_NOT_ACCEPTED");

        // 452 süresi dolmuş -> 409 RESERVATION_NOT_ACCEPTED
        jdbc.update("UPDATE reservations SET expires_at = now() - interval '1 minute' WHERE id = 452");
        assertThatThrownBy(() -> lifecycleService.getAcceptedForAgreement(452L))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("RESERVATION_NOT_ACCEPTED");
    }

    @Test
    void markConvertedOutsideTransactionThrowsIllegalTransactionStateException() {
        assertThatThrownBy(() -> lifecycleService.markConverted(452L))
                .isInstanceOf(IllegalTransactionStateException.class);
    }

    @Test
    void markConvertedInsideTransactionMovesReservedToSoldEmitsSoldOutAndChecksParty() {
        // 403: total=6, reserved=3 (rez 452), sold=3 → convert edilince sold=6 (soldOut!)
        tx.executeWithoutResult(status -> lifecycleService.markConverted(452L));

        assertThat(jdbc.queryForObject("SELECT status FROM reservations WHERE id = 452", String.class))
                .isEqualTo("CONVERTED");

        StockSnapshot stock = stockService.get(403L);
        assertThat(stock.reservedTon()).isEqualByComparingTo("0.000");
        assertThat(stock.soldTon()).isEqualByComparingTo("6.000");
        assertThat(stock.availableTon()).isEqualByComparingTo("0.000");

        assertThat(applicationEvents.stream(ListingSoldOutEvent.class)
                .filter(e -> e.listingId().equals(403L))
                .count()).isEqualTo(1);

        // Seyyidziya'nın ListingSoldOutListener'ı ilanı CLOSED yapmış olmalı
        assertThat(jdbc.queryForObject("SELECT lifecycle FROM listings WHERE id = 403", String.class))
                .isEqualTo("CLOSED");

        // isParty kontrolü
        assertThat(lifecycleService.isParty(452L, 403L)).isTrue();  // alıcı
        assertThat(lifecycleService.isParty(452L, 401L)).isTrue();  // satıcı
        assertThat(lifecycleService.isParty(452L, 402L)).isFalse(); // yabancı
    }
}
