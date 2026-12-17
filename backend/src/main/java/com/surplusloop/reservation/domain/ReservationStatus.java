package com.surplusloop.reservation.domain;

/**
 * Rezervasyon yaşam döngüsü durumları (Bölüm 7.3).
 */
public enum ReservationStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
    CANCELLED,
    EXPIRED,
    CONVERTED
}
