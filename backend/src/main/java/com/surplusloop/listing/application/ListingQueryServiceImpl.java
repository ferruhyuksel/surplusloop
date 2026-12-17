package com.surplusloop.listing.application;

import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.listing.domain.Listing;
import com.surplusloop.listing.infrastructure.ListingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Real implementation of ListingQueryService.
 * IMPORTANT: Delete ListingQueryServiceStub.java when merging this class into develop!
 */
@Service
public class ListingQueryServiceImpl implements ListingQueryService {

    private final ListingRepository listingRepository;
    private final ListingMapper mapper;

    public ListingQueryServiceImpl(ListingRepository listingRepository, ListingMapper mapper) {
        this.listingRepository = listingRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public ListingSummary getSummary(Long listingId) {
        Listing listing = listingRepository.findWithMediaById(listingId)
                .orElseThrow(() -> new NotFoundException("Listing " + listingId + " not found"));
        return mapper.toSummary(listing);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isPublished(Long listingId) {
        return listingRepository.findById(listingId)
                .map(l -> l.getLifecycle() == ListingLifecycle.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Listing " + listingId + " not found"));
    }
}
