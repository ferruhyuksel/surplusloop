package com.surplusloop.listing;

import static org.mockito.Mockito.verify;

import com.surplusloop.contracts.events.ListingSoldOutEvent;
import com.surplusloop.listing.application.ListingService;
import com.surplusloop.listing.application.ListingSoldOutListener;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListingSoldOutListenerTest {

    @Mock
    private ListingService listingService;

    @Test
    @DisplayName("TC-LST-14: ListingSoldOutEvent geldiğinde ilan CLOSED olarak işaretlenir")
    void closesListingOnSoldOutEvent() {
        ListingSoldOutListener listener = new ListingSoldOutListener(listingService);
        listener.onListingSoldOut(new ListingSoldOutEvent(201L));
        verify(listingService).closeBySoldOut(201L);
    }
}
