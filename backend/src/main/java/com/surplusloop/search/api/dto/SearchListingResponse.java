package com.surplusloop.search.api.dto;

import com.surplusloop.search.domain.ListingSearchRow;

import java.math.BigDecimal;
import java.time.Instant;

/** Frontend {@code ListingSummary} (Ek E.1) ile uyumlu arama sonucu satırı. */
public record SearchListingResponse(
        Long id, Long sellerId, String sellerCompanyName, String title,
        Integer diameterMm, String steelGrade, String lengthType, String materialCondition,
        Boolean hasMillCertificate, String city, String district,
        BigDecimal unitPriceTry, BigDecimal minOrderTon, BigDecimal availableTon,
        String displayStatus, String coverPhotoUrl, Instant publishedAt) {

    public static SearchListingResponse from(ListingSearchRow r) {
        return new SearchListingResponse(
                r.getId(), r.getSellerId(), r.getSellerCompanyName(), r.getTitle(),
                r.getDiameterMm(), r.getSteelGrade(), r.getLengthType(), r.getMaterialCondition(),
                r.getHasMillCertificate(), r.getCity(), r.getDistrict(),
                r.getUnitPriceTry(), r.getMinOrderTon(), r.getAvailableTon(),
                "AVAILABLE",
                r.getCoverPhotoFileId() == null ? null : "/api/files/" + r.getCoverPhotoFileId(),
                r.getPublishedAt());
    }
}
