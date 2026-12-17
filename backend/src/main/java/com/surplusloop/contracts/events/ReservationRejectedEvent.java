package com.surplusloop.contracts.events;

/** Yayıncı: Emircan */
public record ReservationRejectedEvent(Long reservationId, Long listingId, Long buyerId, String reason) {}
