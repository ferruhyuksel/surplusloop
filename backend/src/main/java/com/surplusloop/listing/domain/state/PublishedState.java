package com.surplusloop.listing.domain.state;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.listing.domain.Listing;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public final class PublishedState implements ListingLifecycleState {

    private static final Set<String> EDITABLE_FIELDS = Set.of(
            "description", "unitPriceTry", "minOrderTon", "totalQuantityTon",
            "photos", "documents"
    );

    @Override
    public ListingLifecycle lifecycle() {
        return ListingLifecycle.PUBLISHED;
    }

    @Override
    public Set<String> editableFields() {
        return EDITABLE_FIELDS;
    }

    @Override
    public List<String> allowedActions(StockSnapshot stock) {
        return List.of("EDIT", "WITHDRAW");
    }

    @Override
    public void withdraw(Listing listing, StockSnapshot stock) {
        if (stock != null && stock.reservedTon().compareTo(BigDecimal.ZERO) > 0) {
            throw new ConflictException("HAS_ACTIVE_RESERVATIONS",
                    "Aktif rezervasyonu olan ilan yayından kaldırılamaz.");
        }
        listing.transitionTo(ListingLifecycle.WITHDRAWN);
    }

    @Override
    public void close(Listing listing) {
        listing.transitionTo(ListingLifecycle.CLOSED);
    }
}
