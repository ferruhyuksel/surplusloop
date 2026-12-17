package com.surplusloop.reservation.domain;

import com.surplusloop.common.BaseEntity;
import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.reservation.ReservationSummary;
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
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * Rezervasyon kök varlığı: durum makinesi geçişlerini ve süre kurallarını kapsüller (Bölüm 7.3).
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
@Entity
@Table(name = "reservations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Reservation extends BaseEntity {

    private static final int QTY_SCALE = 3;
    private static final int MONEY_SCALE = 2;

    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Column(name = "quantity_ton", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantityTon;

    @Column(name = "unit_price_snapshot", nullable = false, precision = 14, scale = 2)
    private BigDecimal unitPriceSnapshot;

    @Column(name = "buyer_note", length = 500)
    private String buyerNote;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ReservationStatus status;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "decided_at")
    private Instant decidedAt;

    @Column(name = "decision_reason", length = 500)
    private String decisionReason;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    private Reservation(Long listingId,
                        Long buyerId,
                        Long sellerId,
                        BigDecimal quantityTon,
                        BigDecimal unitPriceSnapshot,
                        String buyerNote,
                        Instant expiresAt) {
        this.listingId = listingId;
        this.buyerId = buyerId;
        this.sellerId = sellerId;
        this.quantityTon = quantityTon.setScale(QTY_SCALE, RoundingMode.HALF_UP);
        this.unitPriceSnapshot = unitPriceSnapshot.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
        this.buyerNote = normalizeText(buyerNote);
        this.status = ReservationStatus.PENDING;
        this.expiresAt = expiresAt;
    }

    public static Reservation pending(Long listingId,
                                      Long buyerId,
                                      Long sellerId,
                                      BigDecimal quantityTon,
                                      BigDecimal unitPriceSnapshot,
                                      String buyerNote,
                                      Instant now,
                                      Duration pendingTtl) {
        Objects.requireNonNull(listingId, "listingId must not be null");
        Objects.requireNonNull(buyerId, "buyerId must not be null");
        Objects.requireNonNull(sellerId, "sellerId must not be null");
        Objects.requireNonNull(now, "now must not be null");
        Objects.requireNonNull(pendingTtl, "pendingTtl must not be null");
        if (buyerId.equals(sellerId)) {
            throw new ForbiddenException("OWN_LISTING", "Kendi ilanınızı rezerve edemezsiniz.");
        }
        if (quantityTon == null || quantityTon.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Miktar 0'dan büyük olmalıdır.");
        }
        if (unitPriceSnapshot == null || unitPriceSnapshot.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Birim fiyat 0'dan büyük olmalıdır.");
        }
        return new Reservation(listingId, buyerId, sellerId, quantityTon, unitPriceSnapshot, buyerNote, now.plus(pendingTtl));
    }

    public void accept(Instant now, Duration acceptedTtl) {
        if (this.status != ReservationStatus.PENDING) {
            throw new ConflictException("INVALID_STATE_TRANSITION",
                    "Only PENDING reservations can be accepted (current: " + this.status + ").");
        }
        if (isExpiredAt(now)) {
            throw new ConflictException("RESERVATION_EXPIRED", "Bu rezervasyonun onay süresi dolmuştur.");
        }
        this.status = ReservationStatus.ACCEPTED;
        this.decidedAt = now;
        this.expiresAt = now.plus(acceptedTtl);
    }

    public void reject(Instant now, String reason) {
        if (this.status != ReservationStatus.PENDING) {
            throw new ConflictException("INVALID_STATE_TRANSITION",
                    "Only PENDING reservations can be rejected (current: " + this.status + ").");
        }
        String normalized = normalizeText(reason);
        if (normalized == null) {
            throw new ValidationException("Ret gerekçesi zorunludur.");
        }
        this.status = ReservationStatus.REJECTED;
        this.decidedAt = now;
        this.decisionReason = normalized;
        this.expiresAt = null;
    }

    public void cancel(Instant now, Long byUserId, String reason) {
        if (!isParty(byUserId)) {
            throw new ForbiddenException("Bu rezervasyonu iptal etme yetkiniz yok.");
        }
        boolean isBuyer = this.buyerId.equals(byUserId);
        boolean isSeller = this.sellerId.equals(byUserId);

        if (isBuyer && (this.status == ReservationStatus.PENDING || this.status == ReservationStatus.ACCEPTED)) {
            applyCancel(now, reason);
            return;
        }
        if (isSeller && this.status == ReservationStatus.ACCEPTED) {
            applyCancel(now, reason);
            return;
        }
        throw new ConflictException("INVALID_STATE_TRANSITION",
                "Reservation in status " + this.status + " cannot be cancelled by this party.");
    }

    public void expire(Instant now) {
        if (this.status != ReservationStatus.PENDING && this.status != ReservationStatus.ACCEPTED) {
            throw new ConflictException("INVALID_STATE_TRANSITION",
                    "Only PENDING or ACCEPTED reservations can expire (current: " + this.status + ").");
        }
        this.status = ReservationStatus.EXPIRED;
        this.decidedAt = now;
        this.decisionReason = "Süre doldu";
    }

    public void markConverted(Instant now) {
        if (this.status != ReservationStatus.ACCEPTED) {
            throw new ConflictException("RESERVATION_NOT_ACCEPTED",
                    "Only ACCEPTED reservations can be converted to an agreement (current: " + this.status + ").");
        }
        if (isExpiredAt(now)) {
            throw new ConflictException("RESERVATION_NOT_ACCEPTED",
                    "Accepted reservation has expired and cannot be converted.");
        }
        this.status = ReservationStatus.CONVERTED;
        this.decidedAt = now;
        this.expiresAt = null;
    }

    public boolean isExpiredAt(Instant now) {
        return this.expiresAt != null && !now.isBefore(this.expiresAt);
    }

    public boolean isActive() {
        return this.status == ReservationStatus.PENDING || this.status == ReservationStatus.ACCEPTED;
    }

    public boolean isParty(Long userId) {
        return userId != null && (userId.equals(this.buyerId) || userId.equals(this.sellerId));
    }

    public BigDecimal totalAmountTry() {
        return this.quantityTon.multiply(this.unitPriceSnapshot).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    public ReservationSummary toSummary() {
        return new ReservationSummary(
                getId(),
                this.listingId,
                this.buyerId,
                this.sellerId,
                this.quantityTon,
                this.unitPriceSnapshot,
                this.status.name(),
                this.expiresAt
        );
    }

    private void applyCancel(Instant now, String reason) {
        this.status = ReservationStatus.CANCELLED;
        this.decidedAt = now;
        this.decisionReason = normalizeText(reason);
        this.expiresAt = null;
    }

    private static String normalizeText(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
