package com.surplusloop.agreement.application;

import com.surplusloop.agreement.api.dto.AgreementResponse;
import com.surplusloop.agreement.api.dto.CancelAgreementRequest;
import com.surplusloop.agreement.api.dto.DeliveryResponse;
import com.surplusloop.agreement.api.dto.ProposeAgreementRequest;
import com.surplusloop.agreement.api.dto.RecordDeliveryRequest;
import com.surplusloop.agreement.api.dto.ScheduleDeliveryRequest;
import com.surplusloop.agreement.domain.AgreementAction;
import com.surplusloop.agreement.domain.AgreementStatus;
import com.surplusloop.agreement.domain.AgreementTransitionPolicy;
import com.surplusloop.agreement.domain.Delivery;
import com.surplusloop.agreement.domain.DeliveryMethod;
import com.surplusloop.agreement.domain.SaleAgreement;
import com.surplusloop.agreement.infrastructure.DeliveryRepository;
import com.surplusloop.agreement.infrastructure.SaleAgreementRepository;
import com.surplusloop.commission.domain.CommissionPayer;
import com.surplusloop.commission.domain.CommissionRecord;
import com.surplusloop.commission.domain.CommissionRecordStatus;
import com.surplusloop.commission.domain.CommissionStrategyType;
import com.surplusloop.commission.infrastructure.CommissionRecordRepository;
import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.audit.AuditService;
import com.surplusloop.contracts.audit.EntityType;
import com.surplusloop.contracts.commission.CommissionCalculator;
import com.surplusloop.contracts.commission.CommissionResult;
import com.surplusloop.contracts.events.AgreementConfirmedEvent;
import com.surplusloop.contracts.events.AgreementProposedEvent;
import com.surplusloop.contracts.events.DeliveryRecordedEvent;
import com.surplusloop.contracts.events.DeliveryScheduledEvent;
import com.surplusloop.contracts.events.TransactionCancelledEvent;
import com.surplusloop.contracts.events.TransactionCompletedEvent;
import com.surplusloop.contracts.file.FileStorageService;
import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.contracts.reservation.ReservationLifecycleService;
import com.surplusloop.contracts.reservation.ReservationSummary;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.contracts.user.Role;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.contracts.user.UserSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class AgreementServiceImpl {

    private static final Pattern TURKISH_PLATE_PATTERN =
            Pattern.compile("^(0[1-9]|[1-7][0-9]|8[01])\\s?[A-Z]{1,3}\\s?\\d{2,4}$");

    private final SaleAgreementRepository agreementRepository;
    private final DeliveryRepository deliveryRepository;
    private final CommissionRecordRepository commissionRecordRepository;
    private final AgreementTransitionPolicy transitionPolicy;
    private final ReservationLifecycleService reservationLifecycleService;
    private final StockService stockService;
    private final CommissionCalculator commissionCalculator;
    private final FileStorageService fileStorageService;
    private final AuditService auditService;
    private final CurrentUserProvider currentUserProvider;
    private final UserQueryService userQueryService;
    private final ListingQueryService listingQueryService;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    @Transactional
    public AgreementResponse propose(Long reservationId, ProposeAgreementRequest request) {
        Long sellerId = currentUserProvider.currentUserId();
        ReservationSummary reservation = reservationLifecycleService.getAcceptedForAgreement(reservationId);

        if (!reservation.sellerId().equals(sellerId)) {
            throw new ForbiddenException("Yalnızca ilan sahibi satıcı satış anlaşması önerebilir.");
        }
        if (agreementRepository.existsByReservationIdAndStatusNot(reservationId, AgreementStatus.CANCELLED)) {
            throw new ConflictException("ACTIVE_AGREEMENT_EXISTS", "Bu rezervasyon için zaten aktif bir satış anlaşması bulunmaktadır.");
        }
        if (request.plannedDeliveryDate().isBefore(LocalDate.now(clock))) {
            throw new ValidationException("Planlanan teslimat tarihi geçmiş bir tarih olamaz.");
        }
        if (request.deliveryMethod() == DeliveryMethod.SELLER_DELIVERS
                && (request.deliveryAddress() == null || request.deliveryAddress().isBlank())) {
            throw new ValidationException("Satıcı teslimatında teslimat adresi zorunludur.");
        }

        BigDecimal totalAmount = reservation.quantityTon()
                .multiply(request.unitPriceTry())
                .setScale(2, RoundingMode.HALF_UP);
        CommissionResult preview = commissionCalculator.calculate(totalAmount);

        SaleAgreement saved = agreementRepository.save(SaleAgreement.propose(
                reservation.id(),
                reservation.listingId(),
                reservation.sellerId(),
                reservation.buyerId(),
                reservation.quantityTon(),
                request.unitPriceTry().setScale(2, RoundingMode.HALF_UP),
                totalAmount,
                request.deliveryMethod(),
                request.deliveryAddress(),
                request.plannedDeliveryDate(),
                request.terms(),
                preview.strategyType(),
                preview.parametersJson(),
                preview.amountTry()
        ));

        auditService.record(EntityType.AGREEMENT, saved.getId(), null, AgreementStatus.PROPOSED.name(), sellerId, null);
        eventPublisher.publishEvent(new AgreementProposedEvent(saved.getId(), saved.getSellerId(), saved.getBuyerId()));
        return toResponse(saved, sellerId);
    }

    @Transactional(readOnly = true)
    public AgreementResponse getById(Long agreementId) {
        Long userId = currentUserProvider.currentUserId();
        SaleAgreement agreement = findAgreement(agreementId);
        if (!agreement.isParty(userId) && !currentUserProvider.hasRole(Role.ADMIN)) {
            throw new ForbiddenException("Bu satış anlaşmasına erişim yetkiniz bulunmamaktadır.");
        }
        return toResponse(agreement, userId);
    }

    @Transactional(readOnly = true)
    public List<AgreementResponse> listMine(String role, AgreementStatus status) {
        Long userId = currentUserProvider.currentUserId();
        Specification<SaleAgreement> spec = Specification.where(null);

        if ("SELLER".equalsIgnoreCase(role)) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("sellerId"), userId));
        } else if ("BUYER".equalsIgnoreCase(role)) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("buyerId"), userId));
        } else {
            spec = spec.and((root, query, cb) -> cb.or(
                    cb.equal(root.get("sellerId"), userId),
                    cb.equal(root.get("buyerId"), userId)
            ));
        }

        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }

        return agreementRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "createdAt")).stream()
                .map(a -> toResponse(a, userId))
                .toList();
    }

    @Transactional
    public AgreementResponse confirm(Long agreementId) {
        Long actorId = currentUserProvider.currentUserId();
        SaleAgreement agreement = findAgreement(agreementId);
        AgreementStatus previous = agreement.getStatus();
        transitionPolicy.validate(agreement, AgreementAction.CONFIRM, actorId);

        reservationLifecycleService.markConverted(agreement.getReservationId());

        CommissionResult calculated = commissionCalculator.calculate(agreement.getTotalAmountTry());
        Instant now = Instant.now(clock);

        agreement.markAgreed(calculated.strategyType(), calculated.parametersJson(), calculated.amountTry(), now);
        agreementRepository.save(agreement);

        commissionRecordRepository.save(new CommissionRecord(
                agreement.getId(),
                agreement.getTotalAmountTry(),
                calculated.amountTry(),
                CommissionStrategyType.valueOf(calculated.strategyType()),
                calculated.parametersJson(),
                CommissionPayer.valueOf(calculated.payer()),
                CommissionRecordStatus.ESTIMATED,
                now
        ));

        auditService.record(EntityType.AGREEMENT, agreement.getId(), previous.name(), AgreementStatus.AGREED.name(), actorId, null);
        eventPublisher.publishEvent(new AgreementConfirmedEvent(agreement.getId(), agreement.getSellerId(), agreement.getBuyerId()));
        return toResponse(agreement, actorId);
    }

    @Transactional
    public AgreementResponse scheduleDelivery(Long agreementId, ScheduleDeliveryRequest request) {
        Long actorId = currentUserProvider.currentUserId();
        SaleAgreement agreement = findAgreement(agreementId);
        AgreementStatus previous = agreement.getStatus();
        transitionPolicy.validate(agreement, AgreementAction.SCHEDULE_DELIVERY, actorId);

        if (request.scheduledDate().isBefore(LocalDate.now(clock))) {
            throw new ValidationException("Planlanan sevkiyat tarihi geçmiş bir tarih olamaz.");
        }
        String normalizedPlate = request.vehiclePlate().trim().toUpperCase(Locale.ROOT);
        if (!TURKISH_PLATE_PATTERN.matcher(normalizedPlate).matches()) {
            throw new ValidationException("Geçersiz araç plakası formatı.");
        }

        Delivery delivery = deliveryRepository.findByAgreementId(agreementId)
                .map(existing -> {
                    existing.updateSchedule(request.scheduledDate(), request.carrierName().trim(), normalizedPlate);
                    return existing;
                })
                .orElseGet(() -> Delivery.schedule(
                        agreementId, request.scheduledDate(), request.carrierName().trim(), normalizedPlate
                ));
        deliveryRepository.save(delivery);

        agreement.markDeliveryScheduled();
        agreementRepository.save(agreement);

        auditService.record(EntityType.AGREEMENT, agreement.getId(), previous.name(), AgreementStatus.DELIVERY_SCHEDULED.name(), actorId, null);
        eventPublisher.publishEvent(new DeliveryScheduledEvent(agreement.getId(), agreement.getBuyerId(), request.scheduledDate()));
        return toResponse(agreement, actorId);
    }

    @Transactional
    public AgreementResponse recordDelivery(Long agreementId, RecordDeliveryRequest request) {
        Long actorId = currentUserProvider.currentUserId();
        SaleAgreement agreement = findAgreement(agreementId);
        AgreementStatus previous = agreement.getStatus();
        transitionPolicy.validate(agreement, AgreementAction.RECORD_DELIVERY, actorId);

        if (!fileStorageService.exists(request.proofFileId())) {
            throw new ValidationException("Teslimat kanıt dosyası bulunamadı.");
        }
        if (request.deliveredQuantityTon().compareTo(agreement.getQuantityTon()) != 0) {
            throw new ValidationException("Teslim edilen miktar anlaşma miktarına eşit olmalıdır.");
        }

        Delivery delivery = deliveryRepository.findByAgreementId(agreementId)
                .orElseThrow(() -> new NotFoundException("Anlaşma için sevkiyat planı bulunamadı: " + agreementId));
        delivery.recordDelivery(
                request.deliveredQuantityTon(),
                request.proofFileId(),
                request.receiverName().trim(),
                request.notes(),
                Instant.now(clock)
        );
        deliveryRepository.save(delivery);

        agreement.markDelivered();
        agreementRepository.save(agreement);

        auditService.record(EntityType.AGREEMENT, agreement.getId(), previous.name(), AgreementStatus.DELIVERED.name(), actorId, null);
        eventPublisher.publishEvent(new DeliveryRecordedEvent(agreement.getId(), agreement.getBuyerId()));
        return toResponse(agreement, actorId);
    }

    @Transactional
    public AgreementResponse complete(Long agreementId) {
        Long actorId = currentUserProvider.currentUserId();
        SaleAgreement agreement = findAgreement(agreementId);
        AgreementStatus previous = agreement.getStatus();
        transitionPolicy.validate(agreement, AgreementAction.COMPLETE, actorId);

        agreement.markCompleted(Instant.now(clock));
        agreementRepository.save(agreement);

        commissionRecordRepository.findByAgreementId(agreement.getId())
                .ifPresent(record -> {
                    record.markFinal();
                    commissionRecordRepository.save(record);
                });

        auditService.record(EntityType.AGREEMENT, agreement.getId(), previous.name(), AgreementStatus.COMPLETED.name(), actorId, null);
        eventPublisher.publishEvent(new TransactionCompletedEvent(agreement.getId(), agreement.getSellerId(), agreement.getBuyerId()));
        return toResponse(agreement, actorId);
    }

    @Transactional
    public AgreementResponse cancel(Long agreementId, CancelAgreementRequest request) {
        Long actorId = currentUserProvider.currentUserId();
        SaleAgreement agreement = findAgreement(agreementId);
        AgreementStatus previous = agreement.getStatus();
        transitionPolicy.validate(agreement, AgreementAction.CANCEL, actorId);

        if (previous == AgreementStatus.AGREED || previous == AgreementStatus.DELIVERY_SCHEDULED) {
            stockService.revertSale(agreement.getListingId(), agreement.getQuantityTon());
            commissionRecordRepository.findByAgreementId(agreement.getId())
                    .ifPresent(record -> {
                        record.markVoided();
                        commissionRecordRepository.save(record);
                    });
        }

        agreement.markCancelled(request.reason().trim());
        agreementRepository.save(agreement);

        auditService.record(EntityType.AGREEMENT, agreement.getId(), previous.name(), AgreementStatus.CANCELLED.name(), actorId, request.reason().trim());
        Long notifyUserId = agreement.isSeller(actorId) ? agreement.getBuyerId() : agreement.getSellerId();
        eventPublisher.publishEvent(new TransactionCancelledEvent(agreement.getId(), actorId, notifyUserId, request.reason().trim()));
        return toResponse(agreement, actorId);
    }

    private SaleAgreement findAgreement(Long agreementId) {
        return agreementRepository.findById(agreementId)
                .orElseThrow(() -> new NotFoundException("Satış anlaşması bulunamadı: " + agreementId));
    }

    private AgreementResponse toResponse(SaleAgreement agreement, Long viewerUserId) {
        ListingSummary listing = listingQueryService.getSummary(agreement.getListingId());
        UserSummary seller = userQueryService.getSummary(agreement.getSellerId());
        UserSummary buyer = userQueryService.getSummary(agreement.getBuyerId());
        String commissionStatus = commissionRecordRepository.findByAgreementId(agreement.getId())
                .map(r -> r.getStatus().name())
                .orElse(null);
        DeliveryResponse delivery = deliveryRepository.findByAgreementId(agreement.getId())
                .map(d -> new DeliveryResponse(
                        d.getId(),
                        d.getScheduledDate(),
                        d.getCarrierName(),
                        d.getVehiclePlate(),
                        d.getDeliveredAt(),
                        d.getDeliveredQuantityTon(),
                        d.getProofFileId(),
                        d.getProofFileId() == null ? null : "/api/files/" + d.getProofFileId(),
                        d.getReceiverName(),
                        d.getNotes()
                ))
                .orElse(null);

        return new AgreementResponse(
                agreement.getId(),
                agreement.getReservationId(),
                agreement.getListingId(),
                listing.title(),
                agreement.getSellerId(),
                seller.fullName(),
                seller.companyName(),
                agreement.getBuyerId(),
                buyer.fullName(),
                buyer.companyName(),
                agreement.getQuantityTon(),
                agreement.getUnitPriceTry(),
                agreement.getTotalAmountTry(),
                agreement.getDeliveryMethod(),
                agreement.getDeliveryAddress(),
                agreement.getPlannedDeliveryDate(),
                agreement.getTerms(),
                agreement.getStatus(),
                agreement.getCommissionStrategy(),
                agreement.getCommissionParamsSnapshot(),
                agreement.getCommissionAmountTry(),
                commissionStatus,
                agreement.getCancelReason(),
                agreement.getAgreedAt(),
                agreement.getCompletedAt(),
                agreement.getCreatedAt(),
                delivery,
                transitionPolicy.allowedActions(agreement, viewerUserId)
        );
    }
}
