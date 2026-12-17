package com.surplusloop.listing.api.dto;

import com.surplusloop.contracts.listing.ListingDisplayStatus;
import com.surplusloop.contracts.stock.StockSnapshot;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Matches frontend ListingDetail contract in Appendix E.1.
 */
public record ListingDetailResponse(
        Long id,
        Long sellerId,
        String sellerCompanyName,
        String title,
        String description,
        int diameterMm,
        String steelGrade,
        String lengthType,
        BigDecimal avgLengthM,
        String materialCondition,
        boolean hasMillCertificate,
        String city,
        String district,
        String addressLine,
        BigDecimal unitPriceTry,
        BigDecimal minOrderTon,
        BigDecimal availableTon,
        ListingDisplayStatus displayStatus,
        String coverPhotoUrl,
        Instant publishedAt,
        StockSnapshot stock,
        List<ListingPhotoDto> photos,
        List<ListingDocumentDto> documents,
        List<String> allowedActions
) {
}
