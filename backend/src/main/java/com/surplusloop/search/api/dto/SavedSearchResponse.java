package com.surplusloop.search.api.dto;

import com.surplusloop.search.domain.SavedSearch;

import java.math.BigDecimal;
import java.time.Instant;

public record SavedSearchResponse(
        Long id, String name, Integer diameterMm, String steelGrade, String materialCondition,
        String lengthType, String city, BigDecimal minQuantityTon, BigDecimal maxUnitPriceTry,
        Boolean hasMillCertificate, boolean active, Instant createdAt) {

    public static SavedSearchResponse from(SavedSearch s) {
        return new SavedSearchResponse(s.getId(), s.getName(), s.getDiameterMm(), s.getSteelGrade(),
                s.getMaterialCondition(), s.getLengthType(), s.getCity(), s.getMinQuantityTon(),
                s.getMaxUnitPriceTry(), s.getHasMillCertificate(), s.isActive(), s.getCreatedAt());
    }
}
