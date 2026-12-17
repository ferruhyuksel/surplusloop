package com.surplusloop.contracts.events;

import java.math.BigDecimal;

/** Yayıncı: Emircan */
public record ReservationCreatedEvent(Long reservationId, Long listingId, Long buyerId, Long sellerId, BigDecimal quantityTon) {}
