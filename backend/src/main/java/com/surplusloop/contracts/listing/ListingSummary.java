package com.surplusloop.contracts.listing;

import java.math.BigDecimal;
import java.time.Instant;

public record ListingSummary(
        Long id, Long sellerId, Long companyId, String sellerCompanyName,
        String title, int diameterMm, String steelGrade, String lengthType,
        String materialCondition, boolean hasMillCertificate,
        String city, String district,
        BigDecimal unitPriceTry, BigDecimal minOrderTon,
        ListingLifecycle lifecycle, Long coverPhotoFileId, Instant publishedAt) {}
