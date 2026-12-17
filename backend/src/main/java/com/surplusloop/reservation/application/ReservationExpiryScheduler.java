package com.surplusloop.reservation.application;

import com.surplusloop.reservation.infrastructure.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.List;

/**
 * Süresi dolan PENDING ve ACCEPTED rezervasyonları periyodik olarak düşürür (Bölüm 7.3 R6, 12.4-B).
 * Her rezervasyon {@link ReservationExpiryService#expireSingle(Long)} ile ayrı transaction'da işlenir.
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationExpiryScheduler {

    private final ReservationRepository reservationRepository;
    private final ReservationExpiryService expiryService;
    private final Clock clock;

    @Scheduled(fixedDelayString = "${surplusloop.reservation.expiry-check-ms:60000}")
    public int expireDueReservations() {
        List<Long> expiredIds = reservationRepository.findExpiredIds(
                ReservationServiceImpl.ACTIVE_STATUSES, clock.instant());
        if (expiredIds.isEmpty()) {
            return 0;
        }
        int expiredCount = 0;
        for (Long id : expiredIds) {
            try {
                if (expiryService.expireSingle(id)) {
                    expiredCount++;
                }
            } catch (Exception ex) {
                log.error("Failed to expire reservation id={}", id, ex);
            }
        }
        if (expiredCount > 0) {
            log.info("Expired {} due reservation(s)", expiredCount);
        }
        return expiredCount;
    }
}
