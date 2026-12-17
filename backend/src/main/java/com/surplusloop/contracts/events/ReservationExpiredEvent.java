package com.surplusloop.contracts.events;

/** Yayıncı: Emircan */
public record ReservationExpiredEvent(Long reservationId, Long listingId, Long buyerId, Long sellerId) {}
