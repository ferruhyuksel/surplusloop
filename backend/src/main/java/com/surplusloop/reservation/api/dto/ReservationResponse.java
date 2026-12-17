package com.surplusloop.reservation.api.dto;

import com.surplusloop.reservation.domain.ReservationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Rezervasyon yanıt DTO'su: ilan özeti, taraflar, tutar, {@code expiresAt} ve {@code allowedActions[]}.
 */
public record ReservationResponse(
        Long id,
        Long listingId,
        String listingTitle,
        int diameterMm,
        String steelGrade,
        String city,
        String district,
        Long buyerId,
        String buyerName,
        String buyerCompanyName,
        Long sellerId,
        String sellerName,
        String sellerCompanyName,
        BigDecimal quantityTon,
        BigDecimal unitPriceSnapshot,
        BigDecimal totalAmountTry,
        String buyerNote,
        ReservationStatus status,
        Instant expiresAt,
        Instant decidedAt,
        String decisionReason,
        Instant createdAt,
        Instant updatedAt,
        List<String> allowedActions
) {
}
