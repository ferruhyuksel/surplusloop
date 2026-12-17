package com.surplusloop.listing;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.surplusloop.contracts.events.ListingPublishedEvent;
import com.surplusloop.contracts.events.ListingWithdrawnEvent;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.context.jdbc.Sql;

@RecordApplicationEvents
@Sql("/sql/seyyidziya/listing-fixture.sql")
class ListingLifecycleIT extends AbstractIntegrationTest {

    @Autowired
    private ApplicationEvents applicationEvents;

    @Test
    @DisplayName("TC-LST-19: Yayınla -> geri çek -> yeniden yayınla akışı ve event yayını")
    void publishWithdrawRepublishEmitsEvents() throws Exception {
        mvc.perform(post("/api/listings/202/publish").with(asUser(201, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayStatus").value("AVAILABLE"));

        assertThat(applicationEvents.stream(ListingPublishedEvent.class))
                .anyMatch(e -> e.listingId().equals(202L) && e.sellerId().equals(201L));

        mvc.perform(post("/api/listings/202/withdraw").with(asUser(201, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayStatus").value("WITHDRAWN"));

        assertThat(applicationEvents.stream(ListingWithdrawnEvent.class))
                .anyMatch(e -> e.listingId().equals(202L));

        mvc.perform(post("/api/listings/202/republish").with(asUser(201, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayStatus").value("AVAILABLE"));
    }

    @Test
    @DisplayName("TC-LST-20: Aktif rezervasyonu olan ilan geri çekilemez (409)")
    void withdrawReservedListingReturns409() throws Exception {
        mvc.perform(post("/api/listings/203/withdraw").with(asUser(201, "SELLER")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("HAS_ACTIVE_RESERVATIONS"));
    }
}
