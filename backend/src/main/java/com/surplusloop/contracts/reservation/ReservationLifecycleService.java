package com.surplusloop.contracts.reservation;

public interface ReservationLifecycleService {
    /** ACCEPTED ve süresi dolmamış değilse ConflictException("RESERVATION_NOT_ACCEPTED"). */
    ReservationSummary getAcceptedForAgreement(Long reservationId);
    /** Propagation.MANDATORY. Stoğu kilitler, reserved -> sold, rezervasyon CONVERTED. */
    void markConverted(Long reservationId);
    boolean isParty(Long reservationId, Long userId);
}
