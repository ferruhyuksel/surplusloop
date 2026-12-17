package com.surplusloop.stock;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.stock.domain.ListingStock;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TC-STK-01..05 — {@link ListingStock} birim ve sınır değer testleri.
 */
class ListingStockTest {

    @Test
    void reserveExactAvailableSucceedsAndLeavesZeroAvailable() {
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));
        stock.reserve(new BigDecimal("10.000"));

        assertThat(stock.getReservedTon()).isEqualByComparingTo("10.000");
        assertThat(stock.availableTon()).isEqualByComparingTo("0.000");
        assertThat(stock.isSoldOut()).isFalse();
    }

    @Test
    void reserveExceedingAvailableByOneThousandthThrowsInsufficientQuantity() {
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));
        stock.reserve(new BigDecimal("6.000"));

        assertThatThrownBy(() -> stock.reserve(new BigDecimal("4.001")))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("INSUFFICIENT_QUANTITY");
    }

    @Test
    void changeTotalBelowCommittedThrowsTotalBelowCommitted() {
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));
        stock.reserve(new BigDecimal("4.000"));
        stock.commitSale(new BigDecimal("3.000")); // reserved=1, sold=3, committed=4

        assertThatThrownBy(() -> stock.changeTotal(new BigDecimal("3.999")))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("TOTAL_BELOW_COMMITTED");

        stock.changeTotal(new BigDecimal("4.000"));
        assertThat(stock.availableTon()).isEqualByComparingTo("0.000");
    }

    @Test
    void releaseCommitAndRevertSaleMaintainInvariantsAndSoldOut() {
        ListingStock stock = ListingStock.create(401L, new BigDecimal("5.000"));
        stock.reserve(new BigDecimal("5.000"));
        stock.release(new BigDecimal("2.000"));
        assertThat(stock.getReservedTon()).isEqualByComparingTo("3.000");
        assertThat(stock.availableTon()).isEqualByComparingTo("2.000");

        stock.reserve(new BigDecimal("2.000"));
        stock.commitSale(new BigDecimal("5.000"));
        assertThat(stock.getReservedTon()).isEqualByComparingTo("0.000");
        assertThat(stock.getSoldTon()).isEqualByComparingTo("5.000");
        assertThat(stock.isSoldOut()).isTrue();

        stock.revertSale(new BigDecimal("2.000"));
        assertThat(stock.getSoldTon()).isEqualByComparingTo("3.000");
        assertThat(stock.availableTon()).isEqualByComparingTo("2.000");
        assertThat(stock.isSoldOut()).isFalse();
    }

    @Test
    void invalidBoundsThrowValidationException() {
        assertThatThrownBy(() -> ListingStock.create(401L, BigDecimal.ZERO))
                .isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> ListingStock.create(401L, new BigDecimal("1000.001")))
                .isInstanceOf(ValidationException.class);
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));
        assertThatThrownBy(() -> stock.reserve(new BigDecimal("-1.000")))
                .isInstanceOf(ValidationException.class);
    }
}
