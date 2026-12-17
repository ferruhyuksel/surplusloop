package com.surplusloop.contracts.reservation;

import java.math.BigDecimal;
import java.time.Instant;

public record ReservationSummary(Long id, Long listingId, Long buyerId, Long sellerId,
                                 BigDecimal quantityTon, BigDecimal unitPriceSnapshot,
                                 String status, Instant expiresAt) {}
