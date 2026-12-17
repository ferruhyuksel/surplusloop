package com.surplusloop.listing;

import static org.assertj.core.api.Assertions.assertThat;

import com.surplusloop.contracts.listing.ListingDisplayStatus;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.listing.domain.ListingStatusResolver;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ListingStatusResolverTest {

    private final ListingStatusResolver resolver = new ListingStatusResolver();

    @ParameterizedTest(name = "TC-LST-08: lifecycle={0}, total={1}, reserved={2}, sold={3} -> {4}")
    @MethodSource("cases")
    void resolvesDisplayStatusCorrectly(ListingLifecycle lifecycle, String total, String reserved,
                                        String sold, ListingDisplayStatus expected) {
        StockSnapshot stock = new StockSnapshot(
                1L, new BigDecimal(total), new BigDecimal(reserved), new BigDecimal(sold));
        assertThat(resolver.resolve(lifecycle, stock)).isEqualTo(expected);
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of(ListingLifecycle.DRAFT, "10.000", "0.000", "0.000", ListingDisplayStatus.DRAFT),
                Arguments.of(ListingLifecycle.WITHDRAWN, "10.000", "0.000", "0.000", ListingDisplayStatus.WITHDRAWN),
                Arguments.of(ListingLifecycle.CLOSED, "10.000", "0.000", "10.000", ListingDisplayStatus.SOLD),
                Arguments.of(ListingLifecycle.PUBLISHED, "10.000", "0.000", "10.000", ListingDisplayStatus.SOLD),
                Arguments.of(ListingLifecycle.PUBLISHED, "10.000", "10.000", "0.000", ListingDisplayStatus.RESERVED),
                Arguments.of(ListingLifecycle.PUBLISHED, "10.000", "6.000", "4.000", ListingDisplayStatus.RESERVED),
                Arguments.of(ListingLifecycle.PUBLISHED, "10.000", "3.000", "0.000", ListingDisplayStatus.AVAILABLE),
                Arguments.of(ListingLifecycle.PUBLISHED, "10.000", "0.000", "0.000", ListingDisplayStatus.AVAILABLE)
        );
    }
}
