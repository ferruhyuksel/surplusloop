package com.surplusloop.contracts.stock;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record StockSnapshot(Long listingId, BigDecimal totalTon, BigDecimal reservedTon, BigDecimal soldTon) {
    /** Record bileşeni olmadığı için Jackson bunu kendiliğinden yazmaz; frontend sözleşmesi bu alanı bekliyor. */
    @JsonProperty("availableTon")
    public BigDecimal availableTon() { return totalTon.subtract(reservedTon).subtract(soldTon); }
}
