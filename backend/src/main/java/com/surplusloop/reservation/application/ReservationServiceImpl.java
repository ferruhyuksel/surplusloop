package com.surplusloop.reservation.application;

import com.surplusloop.common.PageResponse;
import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.audit.AuditService;
import com.surplusloop.contracts.audit.EntityType;
import com.surplusloop.contracts.events.ReservationAcceptedEvent;
import com.surplusloop.contracts.events.ReservationCancelledEvent;
import com.surplusloop.contracts.events.ReservationCreatedEvent;
import com.surplusloop.contracts.events.ReservationRejectedEvent;
import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.contracts.user.Role;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.reservation.api.dto.CancelReservationRequest;
import com.surplusloop.reservation.api.dto.CreateReservationRequest;
import com.surplusloop.reservation.api.dto.RejectReservationRequest;
import com.surplusloop.reservation.api.dto.ReservationResponse;
import com.surplusloop.reservation.domain.Reservation;
import com.surplusloop.reservation.domain.ReservationRules;
import com.surplusloop.reservation.domain.ReservationStatus;
import com.surplusloop.reservation.infrastructure.ReservationRepository;
import com.surplusloop.stock.domain.ListingStock;
import com.surplusloop.stock.infrastructure.ListingStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumSet;
import java.util.Set;

/**
 * Rezervasyon iş akışı ve karamsar kilitli eşzamanlılık yönetimi (Bölüm 7.3, 10.2, 12.4-B).
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    static final Set<ReservationStatus> ACTIVE_STATUSES =
            EnumSet.of(ReservationStatus.PENDING, ReservationStatus.ACCEPTED);
    private static final String ACTIVE_RESERVATION_CONSTRAINT = "ux_active_reservation";

    private final ReservationRepository reservationRepository;
    private final ListingStockRepository stockRepository;
    private final ListingQueryService listingQuery;
    private final UserQueryService userQuery;
    private final CurrentUserProvider currentUser;
    private final AuditService audit;
    private final ReservationRules rules;
    private final ReservationMapper mapper;
    private final ReservationProperties properties;
    private final ApplicationEventPublisher events;
    private final Clock clock;

    @Override
    @Transactional
    public ReservationResponse create(Long listingId, CreateReservationRequest request) {
        Long buyerId = currentUser.currentUserId();
        ListingSummary listing = listingQuery.getSummary(listingId);

        // Aynı ilan için eşzamanlı istekler bu satır kilidinde sıraya girer (Bölüm 10.2)
        ListingStock stock = lockStockOrThrow(listingId);

        boolean buyerActive = userQuery.isActive(buyerId);
        boolean hasActiveDuplicate = reservationRepository.existsByListingIdAndBuyerIdAndStatusIn(
                listingId, buyerId, ACTIVE_STATUSES);

        rules.validateForCreation(listing, stock, buyerId, buyerActive, hasActiveDuplicate, request.quantityTon());

        stock.reserve(request.quantityTon());
        stockRepository.save(stock);

        Instant now = clock.instant();
        Reservation reservation = Reservation.pending(
                listingId,
                buyerId,
                listing.sellerId(),
                request.quantityTon(),
                listing.unitPriceTry(),
                request.buyerNote(),
                now,
                properties.pendingTtl()
        );

        Reservation saved;
        try {
            saved = reservationRepository.saveAndFlush(reservation);
        } catch (DataIntegrityViolationException ex) {
            if (isViolationOf(ex, ACTIVE_RESERVATION_CONSTRAINT)) {
                throw new ConflictException("DUPLICATE_ACTIVE_RESERVATION",
                        "Bu ilan için zaten aktif bir rezervasyonunuz bulunuyor.");
            }
            log.error("Unexpected integrity violation while creating reservation listingId={} buyerId={}",
                    listingId, buyerId, ex);
            throw ex;
        }

        audit.record(EntityType.RESERVATION, saved.getId(), null,
                ReservationStatus.PENDING.name(), buyerId, saved.getBuyerNote());
        events.publishEvent(new ReservationCreatedEvent(
                saved.getId(), listingId, buyerId, listing.sellerId(), saved.getQuantityTon()));

        log.info("Created reservation id={} listingId={} buyerId={} qty={}",
                saved.getId(), listingId, buyerId, saved.getQuantityTon());
        return mapper.toResponse(saved, listing, buyerId);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReservationResponse> getMine(ReservationStatus status, Pageable pageable) {
        Long buyerId = currentUser.currentUserId();
        Page<Reservation> page = (status == null)
                ? reservationRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId, pageable)
                : reservationRepository.findByBuyerIdAndStatusOrderByCreatedAtDesc(buyerId, status, pageable);
        return PageResponse.from(page, r -> mapper.toResponse(r, buyerId));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReservationResponse> getIncoming(ReservationStatus status, Long listingId, Pageable pageable) {
        Long sellerId = currentUser.currentUserId();
        Page<Reservation> page;
        if (status != null && listingId != null) {
            page = reservationRepository.findBySellerIdAndStatusAndListingIdOrderByCreatedAtDesc(
                    sellerId, status, listingId, pageable);
        } else if (status != null) {
            page = reservationRepository.findBySellerIdAndStatusOrderByCreatedAtDesc(sellerId, status, pageable);
        } else if (listingId != null) {
            page = reservationRepository.findBySellerIdAndListingIdOrderByCreatedAtDesc(sellerId, listingId, pageable);
        } else {
            page = reservationRepository.findBySellerIdOrderByCreatedAtDesc(sellerId, pageable);
        }
        return PageResponse.from(page, r -> mapper.toResponse(r, sellerId));
    }

    @Override
    @Transactional(readOnly = true)
    public ReservationResponse getById(Long reservationId) {
        Long viewerId = currentUser.currentUserId();
        Reservation reservation = findOrThrow(reservationId);
        if (!reservation.isParty(viewerId) && !currentUser.hasRole(Role.ADMIN)) {
            throw new ForbiddenException("Bu rezervasyonu görüntüleme yetkiniz yok.");
        }
        return mapper.toResponse(reservation, viewerId);
    }

    @Override
    @Transactional
    public ReservationResponse accept(Long reservationId) {
        Long sellerId = currentUser.currentUserId();
        ensureUserActive(sellerId);

        Long listingId = findListingIdOrThrow(reservationId);
        // Eşzamanlı süre dolma veya iptal ile yarışmamak için önce stok satırını kilitle, sonra taze oku
        lockStockOrThrow(listingId);

        Reservation reservation = findOrThrow(reservationId);
        if (!reservation.getSellerId().equals(sellerId)) {
            throw new ForbiddenException("Yalnızca ilan sahibi bu rezervasyonu kabul edebilir.");
        }

        ReservationStatus previous = reservation.getStatus();
        reservation.accept(clock.instant(), properties.acceptedTtl());
        reservationRepository.save(reservation);

        audit.record(EntityType.RESERVATION, reservation.getId(), previous.name(),
                ReservationStatus.ACCEPTED.name(), sellerId, "Satıcı tarafından kabul edildi");
        events.publishEvent(new ReservationAcceptedEvent(
                reservation.getId(), reservation.getListingId(), reservation.getBuyerId(), sellerId));

        log.info("Accepted reservation id={} sellerId={}", reservation.getId(), sellerId);
        return mapper.toResponse(reservation, sellerId);
    }

    @Override
    @Transactional
    public ReservationResponse reject(Long reservationId, RejectReservationRequest request) {
        Long sellerId = currentUser.currentUserId();
        ensureUserActive(sellerId);

        Long listingId = findListingIdOrThrow(reservationId);
        ListingStock stock = lockStockOrThrow(listingId);

        Reservation reservation = findOrThrow(reservationId);
        if (!reservation.getSellerId().equals(sellerId)) {
            throw new ForbiddenException("Yalnızca ilan sahibi bu rezervasyonu reddedebilir.");
        }

        ReservationStatus previous = reservation.getStatus();

        reservation.reject(clock.instant(), request.reason());
        stock.release(reservation.getQuantityTon());

        reservationRepository.save(reservation);
        stockRepository.save(stock);

        audit.record(EntityType.RESERVATION, reservation.getId(), previous.name(),
                ReservationStatus.REJECTED.name(), sellerId, reservation.getDecisionReason());
        events.publishEvent(new ReservationRejectedEvent(
                reservation.getId(), reservation.getListingId(), reservation.getBuyerId(), reservation.getDecisionReason()));

        log.info("Rejected reservation id={} sellerId={} releasedQty={}",
                reservation.getId(), sellerId, reservation.getQuantityTon());
        return mapper.toResponse(reservation, sellerId);
    }

    @Override
    @Transactional
    public ReservationResponse cancel(Long reservationId, CancelReservationRequest request) {
        Long actorId = currentUser.currentUserId();
        ensureUserActive(actorId);

        Long listingId = findListingIdOrThrow(reservationId);
        ListingStock stock = lockStockOrThrow(listingId);

        Reservation reservation = findOrThrow(reservationId);
        if (!reservation.isParty(actorId)) {
            throw new ForbiddenException("Bu rezervasyonu iptal etme yetkiniz yok.");
        }

        ReservationStatus previous = reservation.getStatus();
        String reason = request == null ? null : request.reason();

        reservation.cancel(clock.instant(), actorId, reason);
        stock.release(reservation.getQuantityTon());

        reservationRepository.save(reservation);
        stockRepository.save(stock);

        Long notifyUserId = actorId.equals(reservation.getBuyerId())
                ? reservation.getSellerId()
                : reservation.getBuyerId();

        audit.record(EntityType.RESERVATION, reservation.getId(), previous.name(),
                ReservationStatus.CANCELLED.name(), actorId, reservation.getDecisionReason());
        events.publishEvent(new ReservationCancelledEvent(
                reservation.getId(), reservation.getListingId(), actorId, notifyUserId, reservation.getDecisionReason()));

        log.info("Cancelled reservation id={} byUserId={} releasedQty={}",
                reservation.getId(), actorId, reservation.getQuantityTon());
        return mapper.toResponse(reservation, actorId);
    }

    private Long findListingIdOrThrow(Long reservationId) {
        return reservationRepository.findListingIdById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation " + reservationId + " not found"));
    }

    private Reservation findOrThrow(Long reservationId) {
        return reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Reservation " + reservationId + " not found"));
    }

    private ListingStock lockStockOrThrow(Long listingId) {
        return stockRepository.findByListingIdForUpdate(listingId)
                .orElseThrow(() -> new NotFoundException("Stock for listing " + listingId + " not found"));
    }

    private void ensureUserActive(Long userId) {
        if (!userQuery.isActive(userId)) {
            throw new ForbiddenException("ACCOUNT_SUSPENDED", "Askıdaki hesap ile bu işlem yapılamaz.");
        }
    }

    private static boolean isViolationOf(Throwable ex, String constraintName) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof org.hibernate.exception.ConstraintViolationException cve
                    && constraintName.equalsIgnoreCase(cve.getConstraintName())) {
                return true;
            }
        }
        return false;
    }
}
