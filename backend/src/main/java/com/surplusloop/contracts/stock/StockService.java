package com.surplusloop.contracts.stock;

import java.math.BigDecimal;

public interface StockService {
    /** İlan oluşturulurken (Seyyidziya). Aynı transaction. */
    void initialize(Long listingId, BigDecimal totalTon);
    /** Kilitler; newTotal < reserved + sold ise ConflictException("TOTAL_BELOW_COMMITTED"). */
    void changeTotal(Long listingId, BigDecimal newTotalTon);
    StockSnapshot get(Long listingId);
    java.util.Map<Long, StockSnapshot> getAll(java.util.Collection<Long> listingIds);
    /** Kilitler; AGREED iptalinde (Furkan): sold -= q. */
    void revertSale(Long listingId, BigDecimal quantityTon);
}
