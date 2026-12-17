package com.surplusloop.contracts.stock;

import java.math.BigDecimal;

public record StockSnapshot(Long listingId, BigDecimal totalTon, BigDecimal reservedTon, BigDecimal soldTon) {
    public BigDecimal availableTon() { return totalTon.subtract(reservedTon).subtract(soldTon); }
}
