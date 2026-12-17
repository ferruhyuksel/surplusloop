package com.surplusloop.listing.domain;

import com.surplusloop.contracts.listing.ListingDisplayStatus;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.stock.StockSnapshot;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

/**
 * Computes user-facing displayStatus from lifecycle and StockSnapshot (Section 7.1).
 */
@Component
public class ListingStatusResolver {

    public ListingDisplayStatus resolve(ListingLifecycle lifecycle, StockSnapshot stock) {
        if (lifecycle == ListingLifecycle.DRAFT) {
            return ListingDisplayStatus.DRAFT;
        }
        if (lifecycle == ListingLifecycle.WITHDRAWN) {
            return ListingDisplayStatus.WITHDRAWN;
        }
        if (lifecycle == ListingLifecycle.CLOSED) {
            return ListingDisplayStatus.SOLD;
        }
        if (stock != null && stock.soldTon().compareTo(stock.totalTon()) >= 0) {
            return ListingDisplayStatus.SOLD;
        }
        if (stock != null
                && stock.availableTon().compareTo(BigDecimal.ZERO) <= 0
                && stock.reservedTon().compareTo(BigDecimal.ZERO) > 0) {
            return ListingDisplayStatus.RESERVED;
        }
        return ListingDisplayStatus.AVAILABLE;
    }
}
