package com.surplusloop.listing.application;

import com.surplusloop.contracts.events.ListingSoldOutEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Observer listener: closes a listing when Emircan's stock module publishes ListingSoldOutEvent.
 */
@Component
public class ListingSoldOutListener {

    private static final Logger log = LoggerFactory.getLogger(ListingSoldOutListener.class);

    private final ListingService listingService;

    public ListingSoldOutListener(ListingService listingService) {
        this.listingService = listingService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onListingSoldOut(ListingSoldOutEvent event) {
        log.info("Closing sold-out listing id={}", event.listingId());
        listingService.closeBySoldOut(event.listingId());
    }
}
