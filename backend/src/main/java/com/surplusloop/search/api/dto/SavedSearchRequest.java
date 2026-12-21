package com.surplusloop.search.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SavedSearchRequest(
        @NotBlank(message = "Ad zorunludur") @Size(max = 80, message = "Ad en fazla 80 karakter") String name,
        Integer diameterMm,
        @Size(max = 10) String steelGrade,
        @Size(max = 30) String materialCondition,
        @Size(max = 20) String lengthType,
        @Size(max = 50) String city,
        @DecimalMin(value = "0.001", message = "Miktar pozitif olmalı") BigDecimal minQuantityTon,
        @DecimalMin(value = "0.01", message = "Fiyat pozitif olmalı") BigDecimal maxUnitPriceTry,
        Boolean hasMillCertificate) {}
