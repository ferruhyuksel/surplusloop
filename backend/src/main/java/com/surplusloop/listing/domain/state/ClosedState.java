package com.surplusloop.listing.domain.state;

import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.stock.StockSnapshot;
import java.util.List;
import java.util.Set;

public final class ClosedState implements ListingLifecycleState {

    @Override
    public ListingLifecycle lifecycle() {
        return ListingLifecycle.CLOSED;
    }

    @Override
    public Set<String> editableFields() {
        return Set.of();
    }

    @Override
    public List<String> allowedActions(StockSnapshot stock) {
        return List.of();
    }
}
