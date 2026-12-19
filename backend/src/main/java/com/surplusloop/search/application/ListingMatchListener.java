package com.surplusloop.search.application;

import com.surplusloop.contracts.events.ListingPublishedEvent;
import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.contracts.notification.NotificationPublisher;
import com.surplusloop.contracts.notification.NotificationType;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.search.domain.SavedSearch;
import com.surplusloop.search.infrastructure.SavedSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.HashSet;
import java.util.Set;

/**
 * Observer: ilan yayınlanınca aktif kayıtlı aramalarla eşleştirir ve {@code LISTING_MATCH} bildirimi üretir.
 * Kasıtlı olarak işlemsiz: her okuma/yazma kendi kısa işleminde. Her alıcı ayrı ele alınır; bir alıcıdaki hata
 * diğer alıcıların bildirimini engellemez.
 * İlan sahibine gitmez, pasif aramaya gitmez, aynı ilan + kullanıcı için ikinci kez gitmez (ref_key).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ListingMatchListener {

    private final SavedSearchRepository savedSearches;
    private final ListingQueryService listingQuery;
    private final StockService stockService;
    private final UserQueryService userQuery;
    private final SearchCriteriaMatcher matcher;
    private final NotificationPublisher notifications;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onListingPublished(ListingPublishedEvent event) {
        try {
            handle(event);
        } catch (RuntimeException e) {
            // Eşleşme hatası ilan yayınlamayı bozmamalı.
            log.warn("Eşleşme bildirimi üretilemedi (listingId={}): {}", event.listingId(), e.toString());
        }
    }

    /** Test edilebilirlik için ayrı: event dışında doğrudan çağrılabilir. */
    // AI-assisted: docs/ai-log/polat.md#AI-polat-06 (alıcı bazında hata yakalama)
    public void handle(ListingPublishedEvent event) {
        ListingSummary listing = listingQuery.getSummary(event.listingId());
        StockSnapshot stock = stockService.get(event.listingId());
        Set<Long> notified = new HashSet<>();
        for (SavedSearch s : savedSearches.findByActiveTrue()) {
            Long buyerId = s.getBuyerId();
            if (buyerId.equals(listing.sellerId()) || notified.contains(buyerId)) continue;
            try {
                if (!matcher.matches(s.toCriteria(), listing, stock)) continue;
                if (!userQuery.isActive(buyerId)) continue;
                notifications.notify(buyerId, NotificationType.LISTING_MATCH,
                        "Aramanıza uyan yeni ilan",
                        "\"" + s.getName() + "\" aramanıza uyan yeni bir ilan yayınlandı: " + listing.title(),
                        "/listings/" + listing.id(),
                        "MATCH:" + listing.id() + ":" + buyerId);
                notified.add(buyerId);
            } catch (RuntimeException e) {
                // Bir alıcıdaki hata diğer alıcıların bildirimini engellemesin.
                log.warn("Eşleşme bildirimi atlandı (savedSearch={}, buyer={}): {}", s.getId(), buyerId, e.toString());
            }
        }
    }
}
