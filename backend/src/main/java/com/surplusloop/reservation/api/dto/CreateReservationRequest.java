package com.surplusloop.reservation.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * {@code POST /api/listings/{listingId}/reservations} istek DTO'su.
 */
public record CreateReservationRequest(
        @NotNull(message = "Miktar zorunludur")
        @DecimalMin(value = "0.001", message = "Miktar en az 0.001 ton olmalıdır")
        @DecimalMax(value = "1000.000", message = "Miktar 1000 tonu aşamaz")
        @Digits(integer = 9, fraction = 3, message = "Miktar en fazla 3 ondalık basamak içerebilir")
        BigDecimal quantityTon,

        @Size(max = 500, message = "Alıcı notu en fazla 500 karakter olabilir")
        String buyerNote
) {
}
