package com.surplusloop.reservation.domain;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.stock.domain.ListingStock;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Locale;

/**
 * Rezervasyon oluşturma iş kuralları (Bölüm 7.3 — R1..R5).
 * Her kural ayrı metot ve açık hata kodu ile doğrulanır.
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
@Component
public class ReservationRules {

    public void validateForCreation(ListingSummary listing,
                                    ListingStock lockedStock,
                                    Long buyerId,
                                    boolean buyerActive,
                                    boolean hasActiveDuplicate,
                                    BigDecimal requestedQuantityTon) {
        checkNotOwnListing(listing, buyerId);                  // R1
        checkBuyerActive(buyerActive);                         // R5
        checkListingPublished(listing);                        // R3
        checkNoDuplicateActive(hasActiveDuplicate);            // R4
        checkQuantityBounds(listing, lockedStock, requestedQuantityTon); // R2
    }

    /** R1: Kullanıcı kendi ilanını rezerve edemez (403 OWN_LISTING). */
    public void checkNotOwnListing(ListingSummary listing, Long buyerId) {
        if (buyerId.equals(listing.sellerId())) {
            throw new ForbiddenException("OWN_LISTING", "Kendi ilanınızı rezerve edemezsiniz.");
        }
    }

    /** R5: Askıdaki kullanıcı rezervasyon oluşturamaz (403 ACCOUNT_SUSPENDED). */
    public void checkBuyerActive(boolean buyerActive) {
        if (!buyerActive) {
            throw new ForbiddenException("ACCOUNT_SUSPENDED", "Askıdaki hesap ile rezervasyon oluşturulamaz.");
        }
    }

    /** R3: Sadece PUBLISHED durumundaki ilanlar rezerve edilebilir (409 LISTING_NOT_AVAILABLE). */
    public void checkListingPublished(ListingSummary listing) {
        if (listing.lifecycle() != ListingLifecycle.PUBLISHED) {
            throw new ConflictException("LISTING_NOT_AVAILABLE",
                    "Bu ilan şu anda rezervasyona açık değil (durum: " + listing.lifecycle() + ").");
        }
    }

    /** R4: Aynı alıcı + aynı ilan için tek aktif (PENDING/ACCEPTED) rezervasyon (409 DUPLICATE_ACTIVE_RESERVATION). */
    public void checkNoDuplicateActive(boolean hasActiveDuplicate) {
        if (hasActiveDuplicate) {
            throw new ConflictException("DUPLICATE_ACTIVE_RESERVATION",
                    "Bu ilan için zaten aktif bir rezervasyonunuz bulunuyor.");
        }
    }

    /** R2: minOrder <= quantity <= available (409 BELOW_MIN_ORDER / INSUFFICIENT_QUANTITY). */
    public void checkQuantityBounds(ListingSummary listing, ListingStock lockedStock, BigDecimal quantityTon) {
        if (quantityTon == null || quantityTon.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Talep edilen miktar 0'dan büyük olmalıdır.");
        }
        BigDecimal minOrder = listing.minOrderTon();
        if (minOrder != null && quantityTon.compareTo(minOrder) < 0) {
            throw new ConflictException(
                    "BELOW_MIN_ORDER",
                    String.format(Locale.US, "Requested %.3f t is below minimum order of %.3f t.", quantityTon, minOrder)
            );
        }
        BigDecimal available = lockedStock.availableTon();
        if (quantityTon.compareTo(available) > 0) {
            throw new ConflictException(
                    "INSUFFICIENT_QUANTITY",
                    String.format(Locale.US, "Requested %.3f t but only %.3f t is available.", quantityTon, available)
            );
        }
    }
}
