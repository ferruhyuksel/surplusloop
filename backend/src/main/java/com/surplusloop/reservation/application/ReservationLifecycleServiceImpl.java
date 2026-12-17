package com.surplusloop.reservation.application;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.audit.AuditService;
import com.surplusloop.contracts.audit.EntityType;
import com.surplusloop.contracts.events.ListingSoldOutEvent;
import com.surplusloop.contracts.reservation.ReservationLifecycleService;
import com.surplusloop.contracts.reservation.ReservationSummary;
import com.surplusloop.contracts.user.CurrentUserProvider;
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

/**
 * {@link ReservationLifecycleService} gerçek implementasyonu (Bölüm 7.2, 7.3, 12.4-B).
 * Anlaşma (Furkan) ve denetim erişim kontrolü (Ferruh) modülleri bu kontratı çağırır.
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationLifecycleServiceImpl implements ReservationLifecycleService {

    private final ReservationRepository reservationRepository;
    private final ListingStockRepository stockRepository;
    private final CurrentUserProvider currentUserProvider;
    private final AuditService auditService;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public ReservationSummary getAcceptedForAgreement(Long reservationId) {
        Reservation reservation = findOrThrow(reservationId);
        Instant now = clock.instant();
        if (reservation.getStatus() != ReservationStatus.ACCEPTED || reservation.isExpiredAt(now)) {
            throw new ConflictException("RESERVATION_NOT_ACCEPTED",
                    "Reservation " + reservationId + " is not in an active ACCEPTED state.");
        }
        return reservation.toSummary();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void markConverted(Long reservationId) {
        Long listingId = reservationRepository.findListingIdById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation " + reservationId + " not found"));

        ListingStock stock = stockRepository.findByListingIdForUpdate(listingId)
                .orElseThrow(() -> new NotFoundException("Stock for listing " + listingId + " not found"));

        Reservation reservation = findOrThrow(reservationId);
        Instant now = clock.instant();

        boolean wasSoldOut = stock.isSoldOut();
        ReservationStatus previous = reservation.getStatus();

        reservation.markConverted(now);
        stock.commitSale(reservation.getQuantityTon());

        reservationRepository.save(reservation);
        stockRepository.save(stock);

        Long actorId = currentUserProvider.isAuthenticated() ? currentUserProvider.currentUserId() : null;
        auditService.record(EntityType.RESERVATION, reservation.getId(), previous.name(),
                ReservationStatus.CONVERTED.name(), actorId, "Satış anlaşmasına dönüştü");

        if (!wasSoldOut && stock.isSoldOut()) {
            log.info("Listing sold out on reservation conversion listingId={} reservationId={}",
                    reservation.getListingId(), reservation.getId());
            eventPublisher.publishEvent(new ListingSoldOutEvent(reservation.getListingId()));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isParty(Long reservationId, Long userId) {
        Reservation reservation = findOrThrow(reservationId);
        return reservation.isParty(userId);
    }

    private Reservation findOrThrow(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation " + reservationId + " not found"));
    }
}
