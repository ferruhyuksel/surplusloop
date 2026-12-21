package com.surplusloop.search;

import com.surplusloop.contracts.events.ListingPublishedEvent;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.context.jdbc.Sql;

import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

/** TC-SRC-31..33 — ilan yayınlanınca kayıtlı aramalarla eşleşme (uçtan uca, @Async dahil). */
@Sql("/sql/polat/search-fixture.sql")
class ListingMatchFlowIT extends AbstractIntegrationTest {

    @Autowired ApplicationEventPublisher publisher;

    private int matches(long recipient) {
        return jdbc.queryForObject("SELECT count(*) FROM notifications WHERE recipient_id = ? AND type = 'LISTING_MATCH'",
                Integer.class, recipient);
    }

    private void saveSearches() {
        // 303: Ø16 B500C İzmir min 5 ton → ilan 301'e uyar. 304: Ø12 → uymaz. 301 (ilan sahibi): kendi ilanına uyan arama.
        // 305 (askıda alıcı): uyan ama hesabı askıda → bildirim gitmemeli.
        jdbc.update("""
            INSERT INTO saved_searches (buyer_id, name, diameter_mm, steel_grade, city, min_quantity_ton, active) VALUES
              (303, 'Ø16 İzmir', 16, 'B500C', 'İzmir', 5, TRUE),
              (303, 'Ø16 genel', 16, NULL, NULL, NULL, TRUE),
              (304, 'Ø12',       12, NULL, NULL, NULL, TRUE),
              (301, 'Kendi',     16, NULL, NULL, NULL, TRUE),
              (305, 'Askıda',    16, NULL, NULL, NULL, TRUE)""");
    }

    @Test
    void matchingBuyerIsNotifiedOnce_ownerAndOthersAreNot() {
        saveSearches();
        publisher.publishEvent(new ListingPublishedEvent(301L, 301L));

        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(matches(303)).isEqualTo(1));
        assertThat(matches(304)).isZero();
        assertThat(matches(301)).isZero();
        assertThat(matches(305)).isZero();
    }

    @Test
    void publishingSameListingAgainDoesNotNotifyTwice() throws Exception {
        saveSearches();
        publisher.publishEvent(new ListingPublishedEvent(301L, 301L));
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> assertThat(matches(303)).isEqualTo(1));
        publisher.publishEvent(new ListingPublishedEvent(301L, 301L));
        Thread.sleep(1000);
        assertThat(matches(303)).isEqualTo(1);
    }

    @Test
    void inactiveSavedSearchIsIgnored() {
        jdbc.update("INSERT INTO saved_searches (buyer_id, name, diameter_mm, active) VALUES (303, 'Pasif', 16, FALSE)");
        publisher.publishEvent(new ListingPublishedEvent(301L, 301L));
        // Pasif aramaya bildirim gitmemeli; asenkron işlemin bitmesi için kısa bekleme
        try { Thread.sleep(1500); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        assertThat(matches(303)).isZero();
    }
}
