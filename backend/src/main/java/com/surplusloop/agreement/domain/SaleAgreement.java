package com.surplusloop.agreement.domain;

import com.surplusloop.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "sale_agreements")
public class SaleAgreement extends BaseEntity {

    @Column(name = "reservation_id", nullable = false)
    private Long reservationId;

    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    @Column(name = "quantity_ton", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantityTon;

    @Column(name = "unit_price_try", nullable = false, precision = 14, scale = 2)
    private BigDecimal unitPriceTry;

    @Column(name = "total_amount_try", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmountTry;

    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_method", nullable = false, length = 20)
    private DeliveryMethod deliveryMethod;

    @Column(name = "delivery_address", length = 250)
    private String deliveryAddress;

    @Column(name = "planned_delivery_date", nullable = false)
    private LocalDate plannedDeliveryDate;

    @Column(name = "terms", columnDefinition = "TEXT")
    private String terms;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 25)
    private AgreementStatus status;

    @Column(name = "commission_strategy", length = 30)
    private String commissionStrategy;

    @Column(name = "commission_params_snapshot", columnDefinition = "TEXT")
    private String commissionParamsSnapshot;

    @Column(name = "commission_amount_try", precision = 14, scale = 2)
    private BigDecimal commissionAmountTry;

    @Column(name = "cancel_reason", length = 500)
    private String cancelReason;

    @Column(name = "agreed_at")
    private Instant agreedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public static SaleAgreement propose(Long reservationId,
                                        Long listingId,
                                        Long sellerId,
                                        Long buyerId,
                                        BigDecimal quantityTon,
                                        BigDecimal unitPriceTry,
                                        BigDecimal totalAmountTry,
                                        DeliveryMethod deliveryMethod,
                                        String deliveryAddress,
                                        LocalDate plannedDeliveryDate,
                                        String terms,
                                        String previewStrategy,
                                        String previewParamsJson,
                                        BigDecimal previewCommissionAmount) {
        SaleAgreement agreement = new SaleAgreement();
        agreement.reservationId = reservationId;
        agreement.listingId = listingId;
        agreement.sellerId = sellerId;
        agreement.buyerId = buyerId;
        agreement.quantityTon = quantityTon;
        agreement.unitPriceTry = unitPriceTry;
        agreement.totalAmountTry = totalAmountTry;
        agreement.deliveryMethod = deliveryMethod;
        agreement.deliveryAddress = deliveryAddress;
        agreement.plannedDeliveryDate = plannedDeliveryDate;
        agreement.terms = terms;
        agreement.status = AgreementStatus.PROPOSED;
        agreement.commissionStrategy = previewStrategy;
        agreement.commissionParamsSnapshot = previewParamsJson;
        agreement.commissionAmountTry = previewCommissionAmount;
        return agreement;
    }

    public void markAgreed(String strategyType, String paramsSnapshot, BigDecimal commissionAmount, Instant now) {
        this.status = AgreementStatus.AGREED;
        this.commissionStrategy = strategyType;
        this.commissionParamsSnapshot = paramsSnapshot;
        this.commissionAmountTry = commissionAmount;
        this.agreedAt = now;
    }

    public void markDeliveryScheduled() {
        this.status = AgreementStatus.DELIVERY_SCHEDULED;
    }

    public void markDelivered() {
        this.status = AgreementStatus.DELIVERED;
    }

    public void markCompleted(Instant now) {
        this.status = AgreementStatus.COMPLETED;
        this.completedAt = now;
    }

    public void markCancelled(String reason) {
        this.status = AgreementStatus.CANCELLED;
        this.cancelReason = reason;
    }

    public boolean isSeller(Long userId) {
        return sellerId.equals(userId);
    }

    public boolean isBuyer(Long userId) {
        return buyerId.equals(userId);
    }

    public boolean isParty(Long userId) {
        return isSeller(userId) || isBuyer(userId);
    }
}
