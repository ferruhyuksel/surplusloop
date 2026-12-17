package com.surplusloop.reservation.api.dto;

import jakarta.validation.constraints.Size;

/**
 * {@code POST /api/reservations/{id}/cancel} istek DTO'su.
 */
public record CancelReservationRequest(
        @Size(max = 500, message = "İptal gerekçesi en fazla 500 karakter olabilir")
        String reason
) {
}
