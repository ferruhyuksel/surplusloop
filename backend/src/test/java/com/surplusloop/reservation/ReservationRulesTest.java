package com.surplusloop.reservation;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.reservation.domain.ReservationRules;
import com.surplusloop.stock.domain.ListingStock;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TC-RSV-01..04 — {@link ReservationRules} (R1–R5) birim testleri.
 */
class ReservationRulesTest {

    private final ReservationRules rules = new ReservationRules();

    private ListingSummary listing(Long sellerId, ListingLifecycle lifecycle, String minOrder) {
        return new ListingSummary(
                401L, sellerId, 401L, "Emir Demir A.Ş.", "Ø16 B500C",
                16, "B500C", "STANDARD_12M", "SURPLUS_CLEAN", true,
                "İzmir", "Bornova", new BigDecimal("21500.00"), new BigDecimal(minOrder),
                lifecycle, null, Instant.now()
        );
    }

    @Test
    void r1OwnListingThrowsForbiddenOwnListing() {
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));
        assertThatThrownBy(() -> rules.validateForCreation(
                listing(401L, ListingLifecycle.PUBLISHED, "2.000"),
                stock, 401L, true, false, new BigDecimal("3.000")))
                .isInstanceOf(ForbiddenException.class)
                .extracting("code")
                .isEqualTo("OWN_LISTING");
    }

    @Test
    void r2BelowMinOrderAndExceedingAvailableThrowConflictWithSpecificCodes() {
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));
        ListingSummary published = listing(401L, ListingLifecycle.PUBLISHED, "2.000");

        assertThatThrownBy(() -> rules.validateForCreation(
                published, stock, 402L, true, false, new BigDecimal("1.999")))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("BELOW_MIN_ORDER");

        assertThatThrownBy(() -> rules.validateForCreation(
                published, stock, 402L, true, false, new BigDecimal("10.001")))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("INSUFFICIENT_QUANTITY");
    }

    @Test
    void r3NonPublishedAndR4DuplicateActiveThrowConflict() {
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));

        assertThatThrownBy(() -> rules.validateForCreation(
                listing(401L, ListingLifecycle.DRAFT, "2.000"),
                stock, 402L, true, false, new BigDecimal("3.000")))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("LISTING_NOT_AVAILABLE");

        assertThatThrownBy(() -> rules.validateForCreation(
                listing(401L, ListingLifecycle.PUBLISHED, "2.000"),
                stock, 402L, true, true, new BigDecimal("3.000")))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("DUPLICATE_ACTIVE_RESERVATION");
    }

    @Test
    void r5SuspendedBuyerThrowsForbiddenAndValidPasses() {
        ListingStock stock = ListingStock.create(401L, new BigDecimal("10.000"));
        ListingSummary published = listing(401L, ListingLifecycle.PUBLISHED, "2.000");

        assertThatThrownBy(() -> rules.validateForCreation(
                published, stock, 404L, false, false, new BigDecimal("3.000")))
                .isInstanceOf(ForbiddenException.class)
                .extracting("code")
                .isEqualTo("ACCOUNT_SUSPENDED");

        assertThatCode(() -> rules.validateForCreation(
                published, stock, 402L, true, false, new BigDecimal("2.000")))
                .doesNotThrowAnyException();
    }
}
