package com.surplusloop.listing.domain.state;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.listing.domain.Listing;
import java.time.Instant;
import java.util.List;
import java.util.Set;

/**
 * State design pattern interface for Listing lifecycle transitions.
 * // AI-assisted: docs/ai-log/seyyidziya.md#AI-seyyidziya-03
 */
public interface ListingLifecycleState {

    ListingLifecycle lifecycle();

    Set<String> editableFields();

    List<String> allowedActions(StockSnapshot stock);

    default void ensureEditable(String field) {
        if (!editableFields().contains(field)) {
            throw new ConflictException("INVALID_STATE_TRANSITION",
                    "Field '" + field + "' cannot be edited in state " + lifecycle());
        }
    }

    default void publish(Listing listing, StockSnapshot stock, Instant now) {
        throw invalid("publish");
    }

    default void withdraw(Listing listing, StockSnapshot stock) {
        throw invalid("withdraw");
    }

    default void republish(Listing listing, StockSnapshot stock) {
        throw invalid("republish");
    }

    default void close(Listing listing) {
        throw invalid("close");
    }

    default void ensureDeletable(Listing listing) {
        throw invalid("delete");
    }

    private ConflictException invalid(String action) {
        return new ConflictException("INVALID_STATE_TRANSITION",
                "Action '" + action + "' is not allowed in state " + lifecycle());
    }
}
