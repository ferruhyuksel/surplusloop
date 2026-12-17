package com.surplusloop.reservation;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.contracts.audit.AuditService;
import com.surplusloop.contracts.audit.EntityType;
import com.surplusloop.contracts.events.ReservationCancelledEvent;
import com.surplusloop.contracts.events.ReservationCreatedEvent;
import com.surplusloop.contracts.events.ReservationRejectedEvent;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.reservation.api.dto.CancelReservationRequest;
import com.surplusloop.reservation.api.dto.CreateReservationRequest;
import com.surplusloop.reservation.api.dto.RejectReservationRequest;
import com.surplusloop.reservation.api.dto.ReservationResponse;
import com.surplusloop.reservation.application.ReservationMapper;
import com.surplusloop.reservation.application.ReservationProperties;
import com.surplusloop.reservation.application.ReservationServiceImpl;
import com.surplusloop.reservation.domain.Reservation;
import com.surplusloop.reservation.domain.ReservationRules;
import com.surplusloop.reservation.domain.ReservationStatus;
import com.surplusloop.reservation.infrastructure.ReservationRepository;
import com.surplusloop.stock.domain.ListingStock;
import com.surplusloop.stock.infrastructure.ListingStockRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * TC-RSV-08..10, TC-RSV-24..26 — {@link ReservationServiceImpl} Mockito birim testleri
 * (kilit sırası, release, event ve kısıt eşleme).
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock ReservationRepository reservationRepository;
    @Mock ListingStockRepository stockRepository;
    @Mock ListingQueryService listingQuery;
    @Mock UserQueryService userQuery;
    @Mock CurrentUserProvider currentUser;
    @Mock AuditService audit;
    @Mock ReservationMapper mapper;
    @Mock ApplicationEventPublisher events;

    private final Clock fixedClock = Clock.fixed(Instant.parse("2026-12-17T12:00:00Z"), ZoneOffset.UTC);
    private ReservationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ReservationServiceImpl(
                reservationRepository,
                stockRepository,
                listingQuery,
                userQuery,
                currentUser,
                audit,
                new ReservationRules(),
                mapper,
                new ReservationProperties(24, 72, 60000),
                events,
                fixedClock
        );
    }

    @Test
    void createLocksStockBeforeReservingAndEmitsEventAndAudit() {
        ListingSummary listing = new ListingSummary(
                401L, 401L, 401L, "Emir Demir", "Ø16 B500C",
                16, "B500C", "STANDARD_12M", "SURPLUS_CLEAN", true,
                "İzmir", "Bornova", new BigDecimal("21500.00"), new BigDecimal("2.000"),
                ListingLifecycle.PUBLISHED, null, fixedClock.instant());
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));

        when(currentUser.currentUserId()).thenReturn(402L);
        when(listingQuery.getSummary(401L)).thenReturn(listing);
        when(stockRepository.findByListingIdForUpdate(401L)).thenReturn(Optional.of(stock));
        when(userQuery.isActive(402L)).thenReturn(true);
        when(reservationRepository.existsByListingIdAndBuyerIdAndStatusIn(eq(401L), eq(402L), any())).thenReturn(false);
        when(reservationRepository.saveAndFlush(any(Reservation.class))).thenAnswer(inv -> inv.getArgument(0));
        when(mapper.toResponse(any(Reservation.class), eq(listing), eq(402L))).thenReturn(dummyResponse(ReservationStatus.PENDING));

        service.create(401L, new CreateReservationRequest(new BigDecimal("3.000"), "Acil"));

        assertThat(stock.getReservedTon()).isEqualByComparingTo("3.000");
        assertThat(stock.availableTon()).isEqualByComparingTo("7.000");

        InOrder order = inOrder(stockRepository, reservationRepository, audit, events);
        order.verify(stockRepository).findByListingIdForUpdate(401L);
        order.verify(stockRepository).save(stock);
        order.verify(reservationRepository).saveAndFlush(any(Reservation.class));
        order.verify(audit).record(eq(EntityType.RESERVATION), any(), eq(null), eq("PENDING"), eq(402L), eq("Acil"));
        order.verify(events).publishEvent(any(ReservationCreatedEvent.class));
    }

    @Test
    void rejectLocksStockReleasesQuantityAndEmitsRejectedEvent() {
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));
        stock.reserve(new BigDecimal("4.000"));
        Reservation pending = Reservation.pending(
                401L, 402L, 401L, new BigDecimal("4.000"), new BigDecimal("21500.00"),
                null, fixedClock.instant(), Duration.ofHours(24));

        when(currentUser.currentUserId()).thenReturn(401L);
        when(userQuery.isActive(401L)).thenReturn(true);
        when(reservationRepository.findListingIdById(451L)).thenReturn(Optional.of(401L));
        when(stockRepository.findByListingIdForUpdate(401L)).thenReturn(Optional.of(stock));
        when(reservationRepository.findById(451L)).thenReturn(Optional.of(pending));
        when(mapper.toResponse(pending, 401L)).thenReturn(dummyResponse(ReservationStatus.REJECTED));

        service.reject(451L, new RejectReservationRequest("Teslim tarihi uymuyor"));

        assertThat(pending.getStatus()).isEqualTo(ReservationStatus.REJECTED);
        assertThat(stock.getReservedTon()).isEqualByComparingTo("0.000");
        assertThat(stock.availableTon()).isEqualByComparingTo("10.000");
        verify(events).publishEvent(any(ReservationRejectedEvent.class));
    }

    @Test
    void cancelByBuyerReleasesStockAndNotifiesSeller() {
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));
        stock.reserve(new BigDecimal("3.000"));
        Reservation pending = Reservation.pending(
                401L, 402L, 401L, new BigDecimal("3.000"), new BigDecimal("21500.00"),
                null, fixedClock.instant(), Duration.ofHours(24));

        when(currentUser.currentUserId()).thenReturn(402L);
        when(userQuery.isActive(402L)).thenReturn(true);
        when(reservationRepository.findListingIdById(451L)).thenReturn(Optional.of(401L));
        when(stockRepository.findByListingIdForUpdate(401L)).thenReturn(Optional.of(stock));
        when(reservationRepository.findById(451L)).thenReturn(Optional.of(pending));
        when(mapper.toResponse(pending, 402L)).thenReturn(dummyResponse(ReservationStatus.CANCELLED));

        service.cancel(451L, new CancelReservationRequest("Proje ertelendi"));

        assertThat(pending.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(stock.getReservedTon()).isEqualByComparingTo("0.000");
        verify(events).publishEvent(new ReservationCancelledEvent(null, 401L, 402L, 401L, "Proje ertelendi"));
    }

    @Test
    void createMapsActiveReservationUniqueConstraintToConflict() {
        stubValidCreatePath();
        DataIntegrityViolationException dbEx = new DataIntegrityViolationException(
                "dup",
                new org.hibernate.exception.ConstraintViolationException(
                        "dup", new SQLException("dup", "23505"), "ux_active_reservation"));
        when(reservationRepository.saveAndFlush(any(Reservation.class))).thenThrow(dbEx);

        assertThatThrownBy(() -> service.create(401L, new CreateReservationRequest(new BigDecimal("3.000"), null)))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("DUPLICATE_ACTIVE_RESERVATION");
    }

    @Test
    void createRethrowsOtherConstraintViolationsUnchanged() {
        stubValidCreatePath();
        DataIntegrityViolationException checkEx = new DataIntegrityViolationException(
                "oversell",
                new org.hibernate.exception.ConstraintViolationException(
                        "oversell", new SQLException("oversell", "23514"), "chk_stock_not_oversold"));
        when(reservationRepository.saveAndFlush(any(Reservation.class))).thenThrow(checkEx);

        assertThatThrownBy(() -> service.create(401L, new CreateReservationRequest(new BigDecimal("3.000"), null)))
                .isSameAs(checkEx);
    }

    @Test
    void createRethrowsBareDataIntegrityViolationWithoutCause() {
        stubValidCreatePath();
        DataIntegrityViolationException bareEx = new DataIntegrityViolationException("unexpected");
        when(reservationRepository.saveAndFlush(any(Reservation.class))).thenThrow(bareEx);

        assertThatThrownBy(() -> service.create(401L, new CreateReservationRequest(new BigDecimal("3.000"), null)))
                .isSameAs(bareEx);
    }

    private void stubValidCreatePath() {
        ListingSummary listing = new ListingSummary(
                401L, 401L, 401L, "Emir Demir", "Ø16 B500C",
                16, "B500C", "STANDARD_12M", "SURPLUS_CLEAN", true,
                "İzmir", "Bornova", new BigDecimal("21500.00"), new BigDecimal("2.000"),
                ListingLifecycle.PUBLISHED, null, fixedClock.instant());
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));

        when(currentUser.currentUserId()).thenReturn(402L);
        when(listingQuery.getSummary(401L)).thenReturn(listing);
        when(stockRepository.findByListingIdForUpdate(401L)).thenReturn(Optional.of(stock));
        when(userQuery.isActive(402L)).thenReturn(true);
        when(reservationRepository.existsByListingIdAndBuyerIdAndStatusIn(eq(401L), eq(402L), any())).thenReturn(false);
    }

    private ReservationResponse dummyResponse(ReservationStatus status) {
        return new ReservationResponse(
                451L, 401L, "Ø16", 16, "B500C", "İzmir", "Bornova",
                402L, "Alıcı", "Alıcı Şirket", 401L, "Satıcı", "Satıcı Şirket",
                new BigDecimal("3.000"), new BigDecimal("21500.00"), new BigDecimal("64500.00"),
                null, status, null, null, null, fixedClock.instant(), fixedClock.instant(), List.of());
    }
}
