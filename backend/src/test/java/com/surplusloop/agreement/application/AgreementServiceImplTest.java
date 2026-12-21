package com.surplusloop.agreement.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.surplusloop.agreement.api.dto.CancelAgreementRequest;
import com.surplusloop.agreement.api.dto.ProposeAgreementRequest;
import com.surplusloop.agreement.api.dto.RecordDeliveryRequest;
import com.surplusloop.agreement.api.dto.ScheduleDeliveryRequest;
import com.surplusloop.agreement.domain.AgreementStatus;
import com.surplusloop.agreement.domain.AgreementTransitionPolicy;
import com.surplusloop.agreement.domain.DeliveryMethod;
import com.surplusloop.agreement.domain.SaleAgreement;
import com.surplusloop.agreement.infrastructure.DeliveryRepository;
import com.surplusloop.agreement.infrastructure.SaleAgreementRepository;
import com.surplusloop.commission.infrastructure.CommissionRecordRepository;
import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.common.exception.ValidationException;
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
import java.util.Optional;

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

    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());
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

    private SaleAgreement buildAgreementAt(AgreementStatus status) {
        SaleAgreement agreement = SaleAgreement.propose(
                10L, 1L, 100L, 200L,
                new BigDecimal("4.000"), new BigDecimal("21000.00"), new BigDecimal("84000.00"),
                DeliveryMethod.BUYER_PICKUP, null, LocalDate.of(2026, 12, 25), "Terms",
                "PERCENTAGE", "{\"rate\":0.03}", new BigDecimal("2520.00")
        );
        if (status == AgreementStatus.PROPOSED) return agreement;
        agreement.markAgreed("PERCENTAGE", "{\"rate\":0.03}", new BigDecimal("2520.00"), Instant.parse("2026-12-20T10:00:00Z"));
        if (status == AgreementStatus.AGREED) return agreement;
        agreement.markDeliveryScheduled();
        if (status == AgreementStatus.DELIVERY_SCHEDULED) return agreement;
        agreement.markDelivered();
        return agreement;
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

    @Test
    void proposePropagatesReservationNotAcceptedConflict() {
        when(currentUserProvider.currentUserId()).thenReturn(100L);
        when(reservationLifecycleService.getAcceptedForAgreement(10L))
                .thenThrow(new ConflictException("RESERVATION_NOT_ACCEPTED", "Rezervasyon onaylı değil veya süresi dolmuştur."));

        var req = new ProposeAgreementRequest(
                new BigDecimal("21000.00"), DeliveryMethod.BUYER_PICKUP, null,
                LocalDate.of(2026, 12, 25), "Terms"
        );

        assertThatThrownBy(() -> service.propose(10L, req))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Rezervasyon");
    }

    @Test
    void cancelAfterDeliveredThrowsConflict() throws Exception {
        SaleAgreement delivered = buildAgreementAt(AgreementStatus.DELIVERED);
        when(currentUserProvider.currentUserId()).thenReturn(200L);
        when(agreementRepository.findById(50L)).thenReturn(Optional.of(delivered));

        CancelAgreementRequest req = mapper.readValue("{\"reason\":\"Iptal denemesi\"}", CancelAgreementRequest.class);

        assertThatThrownBy(() -> service.cancel(50L, req))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void recordDeliveryRejectsMismatchedQuantity() throws Exception {
        SaleAgreement scheduled = buildAgreementAt(AgreementStatus.DELIVERY_SCHEDULED);
        when(currentUserProvider.currentUserId()).thenReturn(100L);
        when(agreementRepository.findById(50L)).thenReturn(Optional.of(scheduled));
        when(fileStorageService.exists(511L)).thenReturn(true);

        RecordDeliveryRequest req = mapper.readValue("""
                {"deliveredQuantityTon": 3.500, "receiverName": "Ali Veli", "proofFileId": 511, "notes": "Eksik"}
                """, RecordDeliveryRequest.class);

        assertThatThrownBy(() -> service.recordDelivery(50L, req))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void recordDeliveryRejectsMissingProofFile() throws Exception {
        SaleAgreement scheduled = buildAgreementAt(AgreementStatus.DELIVERY_SCHEDULED);
        when(currentUserProvider.currentUserId()).thenReturn(100L);
        when(agreementRepository.findById(50L)).thenReturn(Optional.of(scheduled));
        when(fileStorageService.exists(999L)).thenReturn(false);

        RecordDeliveryRequest req = mapper.readValue("""
                {"deliveredQuantityTon": 4.000, "receiverName": "Ali Veli", "proofFileId": 999, "notes": "Kanit yok"}
                """, RecordDeliveryRequest.class);

        assertThatThrownBy(() -> service.recordDelivery(50L, req))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void scheduleDeliveryRejectsPastDate() throws Exception {
        SaleAgreement agreed = buildAgreementAt(AgreementStatus.AGREED);
        when(currentUserProvider.currentUserId()).thenReturn(100L);
        when(agreementRepository.findById(50L)).thenReturn(Optional.of(agreed));

        ScheduleDeliveryRequest req = mapper.readValue("""
                {"scheduledDate": "2026-12-19", "carrierName": "Ege Nakliyat", "vehiclePlate": "35 ABC 123"}
                """, ScheduleDeliveryRequest.class);

        assertThatThrownBy(() -> service.scheduleDelivery(50L, req))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void scheduleDeliveryRejectsInvalidTurkishPlate() throws Exception {
        SaleAgreement agreed = buildAgreementAt(AgreementStatus.AGREED);
        when(currentUserProvider.currentUserId()).thenReturn(100L);
        when(agreementRepository.findById(50L)).thenReturn(Optional.of(agreed));

        ScheduleDeliveryRequest req = mapper.readValue("""
                {"scheduledDate": "2026-12-22", "carrierName": "Ege Nakliyat", "vehiclePlate": "99 INVALID"}
                """, ScheduleDeliveryRequest.class);

        assertThatThrownBy(() -> service.scheduleDelivery(50L, req))
                .isInstanceOf(ValidationException.class);
    }
}
