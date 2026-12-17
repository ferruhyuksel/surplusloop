package com.surplusloop.listing.api.dto;

import com.surplusloop.listing.api.validation.ValidDiameter;
import com.surplusloop.listing.domain.LengthType;
import com.surplusloop.listing.domain.MaterialCondition;
import com.surplusloop.listing.domain.SteelGrade;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record UpdateListingRequest(
        @NotBlank @Size(min = 3, max = 120) String title,
        @Size(max = 2000) String description,
        @NotNull @ValidDiameter Integer diameterMm,
        @NotNull SteelGrade steelGrade,
        @NotNull LengthType lengthType,
        @DecimalMin("0.50") @DecimalMax("12.00") BigDecimal avgLengthM,
        @NotNull MaterialCondition materialCondition,
        boolean hasMillCertificate,
        @NotNull @DecimalMin("0.001") @DecimalMax("1000.000") @Digits(integer = 9, fraction = 3) BigDecimal totalQuantityTon,
        @NotNull @DecimalMin("0.001") @Digits(integer = 9, fraction = 3) BigDecimal minOrderTon,
        @NotNull @DecimalMin("0.01") @Digits(integer = 12, fraction = 2) BigDecimal unitPriceTry,
        @NotBlank @Size(max = 50) String city,
        @NotBlank @Size(max = 50) String district,
        @Size(max = 250) String addressLine,
        BigDecimal latitude,
        BigDecimal longitude,
        boolean ownershipDeclared
) {
    @AssertTrue(message = "Kesilmiş parça seçildiğinde ortalama boy 0.5–12.0 m arasında olmalıdır.")
    public boolean isCutLengthValid() {
        if (lengthType != LengthType.CUT_PIECES) {
            return true;
        }
        return avgLengthM != null
                && avgLengthM.compareTo(new BigDecimal("0.5")) >= 0
                && avgLengthM.compareTo(new BigDecimal("12")) <= 0;
    }
}
