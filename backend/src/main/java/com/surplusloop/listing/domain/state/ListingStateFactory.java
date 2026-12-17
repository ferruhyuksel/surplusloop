package com.surplusloop.listing.domain.state;

import com.surplusloop.contracts.listing.ListingLifecycle;
import java.util.EnumMap;
import java.util.Map;

/**
 * Resolves the concrete state object without switch/if chains.
 */
public final class ListingStateFactory {

    private static final Map<ListingLifecycle, ListingLifecycleState> STATES =
            new EnumMap<>(ListingLifecycle.class);

    static {
        STATES.put(ListingLifecycle.DRAFT, new DraftState());
        STATES.put(ListingLifecycle.PUBLISHED, new PublishedState());
        STATES.put(ListingLifecycle.WITHDRAWN, new WithdrawnState());
        STATES.put(ListingLifecycle.CLOSED, new ClosedState());
    }

    private ListingStateFactory() {
    }

    public static ListingLifecycleState of(ListingLifecycle lifecycle) {
        ListingLifecycleState state = STATES.get(lifecycle);
        if (state == null) {
            throw new IllegalArgumentException("Unsupported listing lifecycle: " + lifecycle);
        }
        return state;
    }
}
