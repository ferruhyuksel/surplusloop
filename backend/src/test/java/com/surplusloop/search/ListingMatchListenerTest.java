package com.surplusloop.search;

import com.surplusloop.contracts.events.ListingPublishedEvent;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.contracts.notification.NotificationPublisher;
import com.surplusloop.contracts.notification.NotificationType;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.search.application.ListingMatchListener;
import com.surplusloop.search.application.SearchCriteriaMatcher;
import com.surplusloop.search.domain.SavedSearch;
import com.surplusloop.search.infrastructure.SavedSearchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** TC-SRC-07..12, TC-SRC-34 — eşleşme: sahibe gitmez, pasife gitmez, kullanıcıya bir kez gider; bir alıcıdaki hata diğerlerini engellemez. */
class ListingMatchListenerTest {

    private final SavedSearchRepository searches = mock(SavedSearchRepository.class);
    private final ListingQueryService listings = mock(ListingQueryService.class);
    private final StockService stock = mock(StockService.class);
    private final UserQueryService users = mock(UserQueryService.class);
    private final NotificationPublisher notifications = mock(NotificationPublisher.class);
    private final ListingMatchListener listener =
            new ListingMatchListener(searches, listings, stock, users, new SearchCriteriaMatcher(), notifications);

    private static SavedSearch saved(long buyerId, String name, Integer diameter) {
        SavedSearch s = new SavedSearch();
        s.setBuyerId(buyerId);
        s.setName(name);
        s.setDiameterMm(diameter);
        return s;
    }

    @BeforeEach
    void setUp() {
        when(listings.getSummary(1001L)).thenReturn(new ListingSummary(1001L, 2L, 1L, "Ege Demir", "Ø16 ilan", 16,
                "B500C", "STANDARD_12M", "SURPLUS_CLEAN", true, "İzmir", "Bornova",
                new BigDecimal("21500"), BigDecimal.ONE, ListingLifecycle.PUBLISHED, null, Instant.now()));
        when(stock.get(1001L)).thenReturn(new StockSnapshot(1001L, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ZERO));
        when(users.isActive(anyLong())).thenReturn(true);
    }

    private void verifyMatchSentTo(long buyer, int times) {
        verify(notifications, times(times)).notify(eq(buyer), eq(NotificationType.LISTING_MATCH),
                anyString(), anyString(), eq("/listings/1001"), eq("MATCH:1001:" + buyer));
    }

    @Test
    void matchingBuyerIsNotified() {
        when(searches.findByActiveTrue()).thenReturn(List.of(saved(4, "Ø16", 16)));
        listener.handle(new ListingPublishedEvent(1001L, 2L));
        verifyMatchSentTo(4, 1);
    }

    @Test
    void sellerIsNeverNotifiedAboutOwnListing() {
        when(searches.findByActiveTrue()).thenReturn(List.of(saved(2, "Kendi", 16)));
        listener.handle(new ListingPublishedEvent(1001L, 2L));
        verifyNoInteractions(notifications);
    }

    @Test
    void nonMatchingSearchSendsNothing() {
        when(searches.findByActiveTrue()).thenReturn(List.of(saved(4, "Ø12", 12)));
        listener.handle(new ListingPublishedEvent(1001L, 2L));
        verifyNoInteractions(notifications);
    }

    @Test
    void userWithTwoMatchingSearchesGetsOneNotification() {
        when(searches.findByActiveTrue()).thenReturn(List.of(saved(4, "A", 16), saved(4, "B", null)));
        listener.handle(new ListingPublishedEvent(1001L, 2L));
        verifyMatchSentTo(4, 1);
    }

    @Test
    void suspendedBuyerIsSkipped() {
        when(users.isActive(4L)).thenReturn(false);
        when(searches.findByActiveTrue()).thenReturn(List.of(saved(4, "Ø16", 16)));
        listener.handle(new ListingPublishedEvent(1001L, 2L));
        verifyNoInteractions(notifications);
    }

    @Test
    void failureInHandlerDoesNotPropagateFromEventMethod() {
        when(searches.findByActiveTrue()).thenThrow(new RuntimeException("db"));
        listener.onListingPublished(new ListingPublishedEvent(1001L, 2L)); // fırlatmamalı
    }

    /** TC-SRC-34: bir alıcı için hata olsa da sıradaki alıcı bildirimi alır. */
    @Test
    void failureForOneBuyerDoesNotBlockOthers() {
        when(searches.findByActiveTrue()).thenReturn(List.of(saved(4, "Ø16 bozuk", 16), saved(5, "Ø16", 16)));
        when(users.isActive(4L)).thenThrow(new RuntimeException("DB hatası"));
        when(users.isActive(5L)).thenReturn(true);

        listener.handle(new ListingPublishedEvent(1001L, 2L));

        verifyMatchSentTo(4, 0);
        verifyMatchSentTo(5, 1);
    }
}
