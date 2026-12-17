package com.surplusloop.stock.domain;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.stock.StockSnapshot;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Locale;

/**
 * İlan stok varlığı: kilitlenen satır ({@code SELECT ... FOR UPDATE}) ve miktar bütünlüğü kuralları.
 * <p>
 * Değişmez (invariant): {@code reservedTon >= 0}, {@code soldTon >= 0},
 * {@code reservedTon + soldTon <= totalTon}, {@code 0 < totalTon <= 1000}.
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
@Getter
@Entity
@Table(name = "listing_stocks")
public class ListingStock {

    public static final int SCALE = 3;
    public static final BigDecimal MAX_TOTAL_TON = new BigDecimal("1000.000");
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(SCALE, RoundingMode.HALF_UP);

    @Id
    @Column(name = "listing_id", nullable = false)
    private Long listingId;

    @Column(name = "total_ton", nullable = false, precision = 12, scale = 3)
    private BigDecimal totalTon;

    @Column(name = "reserved_ton", nullable = false, precision = 12, scale = 3)
    private BigDecimal reservedTon;

    @Column(name = "sold_ton", nullable = false, precision = 12, scale = 3)
    private BigDecimal soldTon;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ListingStock() {
    }

    private ListingStock(Long listingId, BigDecimal totalTon) {
        this.listingId = listingId;
        this.totalTon = totalTon;
        this.reservedTon = ZERO;
        this.soldTon = ZERO;
    }

    public static ListingStock create(Long listingId, BigDecimal totalTon) {
        if (listingId == null) {
            throw new ValidationException("Listing ID is required");
        }
        BigDecimal normalizedTotal = normalizeValidTotal(totalTon);
        return new ListingStock(listingId, normalizedTotal);
    }

    public BigDecimal availableTon() {
        return totalTon.subtract(reservedTon).subtract(soldTon).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public BigDecimal committedTon() {
        return reservedTon.add(soldTon).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public void reserve(BigDecimal quantityTon) {
        BigDecimal q = normalizePositive(quantityTon, "quantityTon");
        BigDecimal available = availableTon();
        if (q.compareTo(available) > 0) {
            throw new ConflictException(
                    "INSUFFICIENT_QUANTITY",
                    String.format(Locale.US, "Requested %.3f t but only %.3f t is available.", q, available)
            );
        }
        this.reservedTon = this.reservedTon.add(q).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public void release(BigDecimal quantityTon) {
        BigDecimal q = normalizePositive(quantityTon, "quantityTon");
        if (q.compareTo(this.reservedTon) > 0) {
            throw new ConflictException(
                    "INSUFFICIENT_RESERVED_STOCK",
                    String.format(Locale.US, "Cannot release %.3f t when only %.3f t is reserved.", q, this.reservedTon)
            );
        }
        this.reservedTon = this.reservedTon.subtract(q).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public void commitSale(BigDecimal quantityTon) {
        BigDecimal q = normalizePositive(quantityTon, "quantityTon");
        if (q.compareTo(this.reservedTon) > 0) {
            throw new ConflictException(
                    "INSUFFICIENT_RESERVED_STOCK",
                    String.format(Locale.US, "Cannot commit %.3f t when only %.3f t is reserved.", q, this.reservedTon)
            );
        }
        this.reservedTon = this.reservedTon.subtract(q).setScale(SCALE, RoundingMode.HALF_UP);
        this.soldTon = this.soldTon.add(q).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public void revertSale(BigDecimal quantityTon) {
        BigDecimal q = normalizePositive(quantityTon, "quantityTon");
        if (q.compareTo(this.soldTon) > 0) {
            throw new ConflictException(
                    "INSUFFICIENT_SOLD_STOCK",
                    String.format(Locale.US, "Cannot revert %.3f t when only %.3f t is sold.", q, this.soldTon)
            );
        }
        this.soldTon = this.soldTon.subtract(q).setScale(SCALE, RoundingMode.HALF_UP);
    }

    public void changeTotal(BigDecimal newTotalTon) {
        BigDecimal normalized = normalizeValidTotal(newTotalTon);
        BigDecimal committed = committedTon();
        if (normalized.compareTo(committed) < 0) {
            throw new ConflictException(
                    "TOTAL_BELOW_COMMITTED",
                    String.format(Locale.US, "New total %.3f t cannot be below committed quantity %.3f t.", normalized, committed)
            );
        }
        this.totalTon = normalized;
    }

    public boolean isSoldOut() {
        return this.soldTon.compareTo(this.totalTon) == 0;
    }

    public StockSnapshot toSnapshot() {
        return new StockSnapshot(
                this.listingId,
                this.totalTon.setScale(SCALE, RoundingMode.HALF_UP),
                this.reservedTon.setScale(SCALE, RoundingMode.HALF_UP),
                this.soldTon.setScale(SCALE, RoundingMode.HALF_UP)
        );
    }

    @PrePersist
    @PreUpdate
    protected void touchUpdatedAt() {
        this.updatedAt = Instant.now();
    }

    private static BigDecimal normalizeValidTotal(BigDecimal value) {
        BigDecimal q = normalizePositive(value, "totalTon");
        if (q.compareTo(MAX_TOTAL_TON) > 0) {
            throw new ValidationException("Total quantity cannot exceed 1000.000 t");
        }
        return q;
    }

    private static BigDecimal normalizePositive(BigDecimal value, String field) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException(field + " must be greater than zero");
        }
        return value.setScale(SCALE, RoundingMode.HALF_UP);
    }
}
