package com.surplusloop.contracts.events;

/** Yayıncı: Emircan */
public record ReservationCancelledEvent(Long reservationId, Long listingId, Long cancelledByUserId, Long notifyUserId, String reason) {}
