package com.surplusloop.search;

import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.search.application.SearchCriteriaMatcher;
import com.surplusloop.search.domain.ListingSearchCriteria;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** TC-SRC-01..06 — kayıtlı aramanın bellek içi eşleştirme kuralları. */
class SearchCriteriaMatcherTest {

    private final SearchCriteriaMatcher matcher = new SearchCriteriaMatcher();

    private static ListingSummary listing(ListingLifecycle lifecycle) {
        return new ListingSummary(1L, 10L, 1L, "Demir A.Ş.", "Ø16 ilanı", 16, "B500C", "STANDARD_12M",
                "SURPLUS_CLEAN", true, "İzmir", "Bornova", new BigDecimal("21500.00"), new BigDecimal("2.000"),
                lifecycle, null, Instant.now());
    }

    private static StockSnapshot stock(String total, String reserved, String sold) {
        return new StockSnapshot(1L, new BigDecimal(total), new BigDecimal(reserved), new BigDecimal(sold));
    }

    private static ListingSearchCriteria criteria(List<Integer> d, String grade, String city, String minTon, String maxPrice) {
        return new ListingSearchCriteria(null, d, grade, null, null, city, null,
                minTon == null ? null : new BigDecimal(minTon), maxPrice == null ? null : new BigDecimal(maxPrice), null);
    }

    @Test
    void matchesWhenAllCriteriaSatisfied() {
        var c = criteria(List.of(16), "b500c", "İzmir", "5", "22000");
        assertThat(matcher.matches(c, listing(ListingLifecycle.PUBLISHED), stock("10", "0", "0"))).isTrue();
    }

    @Test
    void doesNotMatchWhenAvailableBelowMinimum() {
        var c = criteria(List.of(16), "B500C", "İzmir", "5", null);
        assertThat(matcher.matches(c, listing(ListingLifecycle.PUBLISHED), stock("10", "4", "3"))).isFalse(); // 3 t müsait
    }

    @Test
    void doesNotMatchWrongDiameterOrPriceOrCity() {
        var l = listing(ListingLifecycle.PUBLISHED);
        var s = stock("10", "0", "0");
        assertThat(matcher.matches(criteria(List.of(12), null, null, null, null), l, s)).isFalse();
        assertThat(matcher.matches(criteria(null, null, null, null, "21000"), l, s)).isFalse();
        assertThat(matcher.matches(criteria(null, null, "Manisa", null, null), l, s)).isFalse();
    }

    @Test
    void neverMatchesNonPublishedOrSoldOutListings() {
        var c = criteria(List.of(16), null, null, null, null);
        assertThat(matcher.matches(c, listing(ListingLifecycle.DRAFT), stock("10", "0", "0"))).isFalse();
        assertThat(matcher.matches(c, listing(ListingLifecycle.WITHDRAWN), stock("10", "0", "0"))).isFalse();
        assertThat(matcher.matches(c, listing(ListingLifecycle.PUBLISHED), stock("10", "5", "5"))).isFalse();
    }

    @Test
    void certificateRequirementIsRespected() {
        var needsCert = new ListingSearchCriteria(null, null, null, null, null, null, null, null, null, true);
        var noCertListing = new ListingSummary(2L, 10L, 1L, "X", "t", 16, "B500C", "STANDARD_12M", "SURPLUS_CLEAN",
                false, "İzmir", "Bornova", BigDecimal.TEN, BigDecimal.ONE, ListingLifecycle.PUBLISHED, null, Instant.now());
        assertThat(matcher.matches(needsCert, noCertListing, stock("5", "0", "0"))).isFalse();
        assertThat(matcher.matches(needsCert, listing(ListingLifecycle.PUBLISHED), stock("5", "0", "0"))).isTrue();
    }

    @Test
    void hasAnyFilterIgnoresTextQuery() {
        assertThat(new ListingSearchCriteria("demir", null, null, null, null, null, null, null, null, null).hasAnyFilter()).isFalse();
        assertThat(criteria(null, "B500C", null, null, null).hasAnyFilter()).isTrue();
    }
}
