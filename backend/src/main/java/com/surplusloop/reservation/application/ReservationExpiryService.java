package com.surplusloop.reservation.application;

import com.surplusloop.contracts.audit.AuditService;
import com.surplusloop.contracts.audit.EntityType;
import com.surplusloop.contracts.events.ReservationExpiredEvent;
import com.surplusloop.reservation.domain.Reservation;
import com.surplusloop.reservation.domain.ReservationStatus;
import com.surplusloop.reservation.infrastructure.ReservationRepository;
import com.surplusloop.stock.domain.ListingStock;
import com.surplusloop.stock.infrastructure.ListingStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

/**
 * Tek bir rezervasyonu bağımsız transaction içinde ({@code REQUIRES_NEW}) düşürür ve stoğu iade eder.
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationExpiryService {

    private final ReservationRepository reservationRepository;
    private final ListingStockRepository stockRepository;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean expireSingle(Long reservationId) {
        Optional<Long> listingIdOpt = reservationRepository.findListingIdById(reservationId);
        if (listingIdOpt.isEmpty()) {
            return false;
        }
        Long listingId = listingIdOpt.get();

        // Önce stok satırını kilitle, ardından rezervasyonu taze oku (L1 cache / yarış koruması)
        Optional<ListingStock> stockOpt = stockRepository.findByListingIdForUpdate(listingId);
        if (stockOpt.isEmpty()) {
            log.warn("Stock missing while expiring reservation id={} listingId={}", reservationId, listingId);
            return false;
        }

        Optional<Reservation> optional = reservationRepository.findById(reservationId);
        if (optional.isEmpty()) {
            return false;
        }
        Reservation reservation = optional.get();
        Instant now = clock.instant();
        if (!reservation.isActive() || !reservation.isExpiredAt(now)) {
            return false;
        }

        ReservationStatus previous = reservation.getStatus();
        ListingStock stock = stockOpt.get();

        reservation.expire(now);
        stock.release(reservation.getQuantityTon());

        reservationRepository.save(reservation);
        stockRepository.save(stock);

        // actorUserId = null → SYSTEM
        auditService.record(EntityType.RESERVATION, reservation.getId(), previous.name(),
                ReservationStatus.EXPIRED.name(), null, "Süre doldu");
        eventPublisher.publishEvent(new ReservationExpiredEvent(
                reservation.getId(), reservation.getListingId(), reservation.getBuyerId(), reservation.getSellerId()));

        log.info("Expired reservation id={} listingId={} releasedQty={}",
                reservation.getId(), reservation.getListingId(), reservation.getQuantityTon());
        return true;
    }
}
