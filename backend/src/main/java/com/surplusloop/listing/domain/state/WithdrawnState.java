package com.surplusloop.listing.domain.state;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.listing.domain.Listing;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public final class WithdrawnState implements ListingLifecycleState {

    @Override
    public ListingLifecycle lifecycle() {
        return ListingLifecycle.WITHDRAWN;
    }

    @Override
    public Set<String> editableFields() {
        return DraftState.ALL_EDITABLE_FIELDS;
    }

    @Override
    public List<String> allowedActions(StockSnapshot stock) {
        boolean canRepublish = stock != null && stock.availableTon().compareTo(BigDecimal.ZERO) > 0;
        return canRepublish ? List.of("EDIT", "REPUBLISH") : List.of("EDIT");
    }

    @Override
    public void republish(Listing listing, StockSnapshot stock) {
        if (stock == null || stock.availableTon().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ConflictException("NO_AVAILABLE_STOCK",
                    "Müsait stoku olmayan ilan yeniden yayınlanamaz.");
        }
        if (listing.getPhotos().isEmpty()) {
            throw new ConflictException("PHOTO_REQUIRED",
                    "Yayınlamak için en az 1 fotoğraf yüklenmelidir.");
        }
        if (!listing.isOwnershipDeclared()) {
            throw new ConflictException("OWNERSHIP_NOT_DECLARED",
                    "Yayınlamak için sahiplik beyanı onaylanmalıdır.");
        }
        listing.transitionTo(ListingLifecycle.PUBLISHED);
    }
}
