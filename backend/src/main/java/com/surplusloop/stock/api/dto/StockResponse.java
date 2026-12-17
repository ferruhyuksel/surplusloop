package com.surplusloop.stock.api.dto;

import com.surplusloop.contracts.stock.StockSnapshot;

import java.math.BigDecimal;

/**
 * {@code GET /api/stocks/{listingId}} yanıt DTO'su (Ek E.1 StockSnapshot ile birebir).
 */
public record StockResponse(
        Long listingId,
        BigDecimal totalTon,
        BigDecimal reservedTon,
        BigDecimal soldTon,
        BigDecimal availableTon
) {
    public static StockResponse from(StockSnapshot snapshot) {
        return new StockResponse(
                snapshot.listingId(),
                snapshot.totalTon(),
                snapshot.reservedTon(),
                snapshot.soldTon(),
                snapshot.availableTon()
        );
    }
}
