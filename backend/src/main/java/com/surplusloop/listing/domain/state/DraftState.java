package com.surplusloop.listing.domain.state;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.listing.domain.Listing;
import java.time.Instant;
import java.util.List;
import java.util.Set;

public final class DraftState implements ListingLifecycleState {

    public static final Set<String> ALL_EDITABLE_FIELDS = Set.of(
            "title", "description", "diameterMm", "steelGrade", "lengthType", "avgLengthM",
            "materialCondition", "hasMillCertificate", "minOrderTon", "unitPriceTry",
            "totalQuantityTon", "city", "district", "addressLine",
            "latitude", "longitude", "ownershipDeclared",
            "photos", "documents"
    );

    @Override
    public ListingLifecycle lifecycle() {
        return ListingLifecycle.DRAFT;
    }

    @Override
    public Set<String> editableFields() {
        return ALL_EDITABLE_FIELDS;
    }

    @Override
    public List<String> allowedActions(StockSnapshot stock) {
        return List.of("EDIT", "PUBLISH", "DELETE");
    }

    @Override
    public void publish(Listing listing, StockSnapshot stock, Instant now) {
        if (listing.getTitle() == null || listing.getTitle().isBlank()
                || listing.getSpecification() == null || !listing.getSpecification().isComplete()
                || listing.getUnitPriceTry() == null || listing.getUnitPriceTry().signum() <= 0
                || listing.getCity() == null || listing.getCity().isBlank()
                || listing.getDistrict() == null || listing.getDistrict().isBlank()) {
            throw new ConflictException("LISTING_INCOMPLETE",
                    "Başlık, spesifikasyon, fiyat ve konum alanları eksiksiz doldurulmalıdır.");
        }
        if (!listing.isOwnershipDeclared()) {
            throw new ConflictException("OWNERSHIP_NOT_DECLARED",
                    "Yayınlamak için sahiplik beyanı onaylanmalıdır.");
        }
        if (listing.getPhotos().isEmpty()) {
            throw new ConflictException("PHOTO_REQUIRED",
                    "Yayınlamak için en az 1 fotoğraf yüklenmelidir.");
        }
        if (stock == null || listing.getMinOrderTon().compareTo(stock.totalTon()) > 0) {
            throw new ConflictException("MIN_ORDER_EXCEEDS_TOTAL",
                    "Minimum sipariş miktarı toplam stoktan büyük olamaz.");
        }
        listing.markPublished(now);
    }

    @Override
    public void ensureDeletable(Listing listing) {
        // Allowed in DRAFT state
    }
}
