package com.surplusloop.reservation.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /api/reservations/{id}/reject} istek DTO'su (gerekçe zorunlu).
 */
public record RejectReservationRequest(
        @NotBlank(message = "Ret gerekçesi zorunludur")
        @Size(max = 500, message = "Gerekçe en fazla 500 karakter olabilir")
        String reason
) {
}
