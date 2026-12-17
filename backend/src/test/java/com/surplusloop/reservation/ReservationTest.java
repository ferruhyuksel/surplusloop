package com.surplusloop.reservation;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.reservation.domain.Reservation;
import com.surplusloop.reservation.domain.ReservationStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TC-RSV-05..07 — {@link Reservation} durum geçişleri birim testleri.
 */
class ReservationTest {

    private static final Instant T0 = Instant.parse("2026-12-17T12:00:00Z");

    private Reservation newPending() {
        return Reservation.pending(
                401L, 402L, 401L,
                new BigDecimal("3.000"), new BigDecimal("21500.00"),
                "Test notu", T0, Duration.ofHours(24));
    }

    @Test
    void pendingAcceptConvertHappyPath() {
        Reservation r = newPending();
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.PENDING);
        assertThat(r.getExpiresAt()).isEqualTo(T0.plus(Duration.ofHours(24)));

        Instant t1 = T0.plus(Duration.ofHours(2));
        r.accept(t1, Duration.ofHours(72));
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.ACCEPTED);
        assertThat(r.getExpiresAt()).isEqualTo(t1.plus(Duration.ofHours(72)));

        Instant t2 = t1.plus(Duration.ofHours(5));
        r.markConverted(t2);
        assertThat(r.getStatus()).isEqualTo(ReservationStatus.CONVERTED);
        assertThat(r.getExpiresAt()).isNull();
        assertThat(r.totalAmountTry()).isEqualByComparingTo("64500.00");
    }

    @Test
    void expiredPendingCannotBeAcceptedAndExpiredAcceptedCannotConvert() {
        Reservation pending = newPending();
        assertThatThrownBy(() -> pending.accept(T0.plus(Duration.ofHours(25)), Duration.ofHours(72)))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("RESERVATION_EXPIRED");

        Reservation accepted = newPending();
        accepted.accept(T0.plus(Duration.ofHours(1)), Duration.ofHours(72));
        assertThatThrownBy(() -> accepted.markConverted(T0.plus(Duration.ofHours(74))))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("RESERVATION_NOT_ACCEPTED");
    }

    @Test
    void cancelAndRejectEnforcePartyAndStateRules() {
        // Satıcı PENDING rezervasyonu iptal edemez (reddetmelidir)
        Reservation pending = newPending();
        assertThatThrownBy(() -> pending.cancel(T0.plusSeconds(60), 401L, "İptal"))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("INVALID_STATE_TRANSITION");

        // Yabancı kullanıcı iptal edemez
        assertThatThrownBy(() -> pending.cancel(T0.plusSeconds(60), 999L, "İptal"))
                .isInstanceOf(ForbiddenException.class);

        // Alıcı PENDING'i iptal edebilir, sonra tekrar iptal/kabul edilemez
        pending.cancel(T0.plusSeconds(60), 402L, "Vazgeçtim");
        assertThat(pending.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThatThrownBy(() -> pending.accept(T0.plusSeconds(120), Duration.ofHours(72)))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("INVALID_STATE_TRANSITION");

        // Satıcı ACCEPTED rezervasyonu iptal edebilir
        Reservation accepted = newPending();
        accepted.accept(T0.plusSeconds(60), Duration.ofHours(72));
        accepted.cancel(T0.plusSeconds(120), 401L, "Stok planı değişti");
        assertThat(accepted.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
    }
}
