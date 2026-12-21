package com.surplusloop.agreement.application;

import com.surplusloop.agreement.api.dto.ProposeAgreementRequest;
import com.surplusloop.agreement.domain.AgreementStatus;
import com.surplusloop.agreement.domain.AgreementTransitionPolicy;
import com.surplusloop.agreement.domain.DeliveryMethod;
import com.surplusloop.agreement.infrastructure.DeliveryRepository;
import com.surplusloop.agreement.infrastructure.SaleAgreementRepository;
import com.surplusloop.commission.infrastructure.CommissionRecordRepository;
import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.contracts.audit.AuditService;
import com.surplusloop.contracts.commission.CommissionCalculator;
import com.surplusloop.contracts.file.FileStorageService;
import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.reservation.ReservationLifecycleService;
import com.surplusloop.contracts.reservation.ReservationSummary;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.contracts.user.UserQueryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgreementServiceImplTest {

    @Mock private SaleAgreementRepository agreementRepository;
    @Mock private DeliveryRepository deliveryRepository;
    @Mock private CommissionRecordRepository commissionRecordRepository;
    @Mock private ReservationLifecycleService reservationLifecycleService;
    @Mock private StockService stockService;
    @Mock private CommissionCalculator commissionCalculator;
    @Mock private FileStorageService fileStorageService;
    @Mock private AuditService auditService;
    @Mock private CurrentUserProvider currentUserProvider;
    @Mock private UserQueryService userQueryService;
    @Mock private ListingQueryService listingQueryService;
    @Mock private ApplicationEventPublisher eventPublisher;

    private AgreementServiceImpl service;

    @BeforeEach
    void setUp() {
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-20T10:00:00Z"), ZoneOffset.UTC);
        service = new AgreementServiceImpl(
                agreementRepository, deliveryRepository, commissionRecordRepository,
                new AgreementTransitionPolicy(), reservationLifecycleService, stockService,
                commissionCalculator, fileStorageService, auditService,
                currentUserProvider, userQueryService, listingQueryService, eventPublisher, fixedClock
        );
    }

    @Test
    void proposeRejectsNonOwnerSeller() {
        when(currentUserProvider.currentUserId()).thenReturn(999L);
        when(reservationLifecycleService.getAcceptedForAgreement(10L))
                .thenReturn(new ReservationSummary(10L, 1L, 20L, 100L, new BigDecimal("4.000"),
                        new BigDecimal("21000.00"), "ACCEPTED", Instant.parse("2026-12-22T10:00:00Z")));

        var req = new ProposeAgreementRequest(
                new BigDecimal("21000.00"), DeliveryMethod.BUYER_PICKUP, null,
                LocalDate.of(2026, 12, 25), "Terms"
        );

        assertThatThrownBy(() -> service.propose(10L, req))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void proposeRejectsDuplicateActiveAgreement() {
        when(currentUserProvider.currentUserId()).thenReturn(100L);
        when(reservationLifecycleService.getAcceptedForAgreement(10L))
                .thenReturn(new ReservationSummary(10L, 1L, 20L, 100L, new BigDecimal("4.000"),
                        new BigDecimal("21000.00"), "ACCEPTED", Instant.parse("2026-12-22T10:00:00Z")));
        when(agreementRepository.existsByReservationIdAndStatusNot(10L, AgreementStatus.CANCELLED))
                .thenReturn(true);

        var req = new ProposeAgreementRequest(
                new BigDecimal("21000.00"), DeliveryMethod.BUYER_PICKUP, null,
                LocalDate.of(2026, 12, 25), "Terms"
        );

        assertThatThrownBy(() -> service.propose(10L, req))
                .isInstanceOf(ConflictException.class);
    }
}
