package com.surplusloop.contracts.listing;

public interface ListingQueryService {
    ListingSummary getSummary(Long listingId);   // yoksa NotFoundException
    boolean isPublished(Long listingId);
}
