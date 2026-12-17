package com.surplusloop.contracts.events;

/** Yayıncı: Emircan */
public record ReservationAcceptedEvent(Long reservationId, Long listingId, Long buyerId, Long sellerId) {}
