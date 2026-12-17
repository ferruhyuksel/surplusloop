package com.surplusloop.listing;

import static org.assertj.core.api.Assertions.*;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.listing.domain.*;
import com.surplusloop.listing.domain.state.ListingStateFactory;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.test.util.ReflectionTestUtils;

class ListingStateTest {

    private static final StockSnapshot AVAILABLE_STOCK =
            new StockSnapshot(1L, new BigDecimal("10.000"), BigDecimal.ZERO, BigDecimal.ZERO);
    private static final StockSnapshot RESERVED_STOCK =
            new StockSnapshot(1L, new BigDecimal("10.000"), new BigDecimal("3.000"), BigDecimal.ZERO);
    private static final StockSnapshot ZERO_AVAILABLE_STOCK =
            new StockSnapshot(1L, new BigDecimal("10.000"), new BigDecimal("10.000"), BigDecimal.ZERO);

    private Listing newDraft(boolean withPhoto, boolean ownershipDeclared) {
        RebarSpecification spec = new RebarSpecification(
                16, SteelGrade.B500C, LengthType.STANDARD_12M, null,
                MaterialCondition.SURPLUS_CLEAN, true);
        Listing listing = Listing.createDraft(
                2L, 1L, "Ø16 B500C Test", "Açıklama", spec,
                new BigDecimal("2.000"), new BigDecimal("21500.00"),
                "İzmir", "Bornova", "Adres",
                new BigDecimal("38.450000"), new BigDecimal("27.200000"),
                ownershipDeclared);
        if (withPhoto) {
            ListingPhoto photo = listing.addPhoto(9001L);
            ReflectionTestUtils.setField(photo, "id", 1L);
        }
        return listing;
    }

    @Test
    @DisplayName("TC-LST-01: DRAFT ilanı ön şartlar tamsa PUBLISHED olur")
    void draftPublishSucceeds() {
        Listing listing = newDraft(true, true);
        Instant now = Instant.parse("2026-12-20T10:00:00Z");

        listing.publish(AVAILABLE_STOCK, now);

        assertThat(listing.getLifecycle()).isEqualTo(ListingLifecycle.PUBLISHED);
        assertThat(listing.getPublishedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("TC-LST-02: Fotoğrafsız DRAFT yayınlanamaz (PHOTO_REQUIRED)")
    void draftPublishWithoutPhotoThrows() {
        Listing listing = newDraft(false, true);
        assertThatThrownBy(() -> listing.publish(AVAILABLE_STOCK, Instant.now()))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("PHOTO_REQUIRED");
    }

    @Test
    @DisplayName("TC-LST-03: Sahiplik beyanı olmadan DRAFT yayınlanamaz (OWNERSHIP_NOT_DECLARED)")
    void draftPublishWithoutOwnershipThrows() {
        Listing listing = newDraft(true, false);
        assertThatThrownBy(() -> listing.publish(AVAILABLE_STOCK, Instant.now()))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("OWNERSHIP_NOT_DECLARED");
    }

    @Test
    @DisplayName("TC-LST-04: Aktif rezervasyonu olan PUBLISHED ilan geri çekilemez")
    void publishedWithdrawWithReservationThrows() {
        Listing listing = newDraft(true, true);
        listing.publish(AVAILABLE_STOCK, Instant.now());

        assertThatThrownBy(() -> listing.withdraw(RESERVED_STOCK))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("HAS_ACTIVE_RESERVATIONS");
    }

    @Test
    @DisplayName("TC-LST-05: WITHDRAWN ilan müsait stok varsa yeniden yayınlanabilir")
    void withdrawnRepublishSucceedsWhenAvailable() {
        Listing listing = newDraft(true, true);
        listing.publish(AVAILABLE_STOCK, Instant.now());
        listing.withdraw(AVAILABLE_STOCK);

        listing.republish(AVAILABLE_STOCK);
        assertThat(listing.getLifecycle()).isEqualTo(ListingLifecycle.PUBLISHED);
    }

    @Test
    @DisplayName("TC-LST-06: WITHDRAWN ilan müsait stok yoksa yeniden yayınlanamaz")
    void withdrawnRepublishThrowsWithoutAvailableStock() {
        Listing listing = newDraft(true, true);
        listing.publish(AVAILABLE_STOCK, Instant.now());
        listing.withdraw(AVAILABLE_STOCK);

        assertThatThrownBy(() -> listing.republish(ZERO_AVAILABLE_STOCK))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("NO_AVAILABLE_STOCK");
    }

    @ParameterizedTest(name = "TC-LST-07: {0} durumunda {1} yasak -> INVALID_STATE_TRANSITION")
    @MethodSource("invalidTransitions")
    void invalidTransitionsThrowConflict(ListingLifecycle lifecycle, String action) {
        Listing listing = newDraft(true, true);
        listing.transitionTo(lifecycle);

        assertThatThrownBy(() -> {
            switch (action) {
                case "publish" -> listing.publish(AVAILABLE_STOCK, Instant.now());
                case "withdraw" -> listing.withdraw(AVAILABLE_STOCK);
                case "republish" -> listing.republish(AVAILABLE_STOCK);
                case "close" -> listing.close();
                case "delete" -> listing.ensureDeletable();
                case "editDiameter" -> ListingStateFactory.of(lifecycle).ensureEditable("diameterMm");
                default -> fail("Unexpected action: " + action);
            }
        }).isInstanceOf(ConflictException.class)
          .extracting("code").isEqualTo("INVALID_STATE_TRANSITION");
    }

    static Stream<Arguments> invalidTransitions() {
        return Stream.of(
                Arguments.of(ListingLifecycle.DRAFT, "withdraw"),
                Arguments.of(ListingLifecycle.DRAFT, "republish"),
                Arguments.of(ListingLifecycle.DRAFT, "close"),
                Arguments.of(ListingLifecycle.PUBLISHED, "publish"),
                Arguments.of(ListingLifecycle.PUBLISHED, "republish"),
                Arguments.of(ListingLifecycle.PUBLISHED, "delete"),
                Arguments.of(ListingLifecycle.PUBLISHED, "editDiameter"),
                Arguments.of(ListingLifecycle.WITHDRAWN, "publish"),
                Arguments.of(ListingLifecycle.WITHDRAWN, "withdraw"),
                Arguments.of(ListingLifecycle.WITHDRAWN, "delete"),
                Arguments.of(ListingLifecycle.CLOSED, "publish"),
                Arguments.of(ListingLifecycle.CLOSED, "withdraw"),
                Arguments.of(ListingLifecycle.CLOSED, "republish"),
                Arguments.of(ListingLifecycle.CLOSED, "delete"),
                Arguments.of(ListingLifecycle.CLOSED, "editDiameter")
        );
    }

    @Test
    @DisplayName("TC-LST-21: PUBLISHED ilanda latitude değişirse INVALID_STATE_TRANSITION fırlatır")
    void publishedLatitudeChangeThrowsConflict() {
        Listing listing = newDraft(true, true);
        listing.publish(AVAILABLE_STOCK, Instant.now());

        assertThatThrownBy(() -> listing.updateLocation(
                "İzmir", "Bornova", "Adres",
                new BigDecimal("39.000000"), new BigDecimal("27.200000")))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("INVALID_STATE_TRANSITION");
    }

    @Test
    @DisplayName("TC-LST-22: DRAFT ilanda latitude ve longitude değiştirilebilir")
    void draftLatitudeChangeSucceeds() {
        Listing listing = newDraft(true, true);

        var changed = listing.updateLocation(
                "İzmir", "Bornova", "Adres",
                new BigDecimal("38.500000"), new BigDecimal("27.250000"));

        assertThat(changed).containsExactly("latitude", "longitude");
        assertThat(listing.getLatitude()).isEqualByComparingTo("38.500000");
        assertThat(listing.getLongitude()).isEqualByComparingTo("27.250000");
    }

    @Test
    @DisplayName("TC-LST-23: PUBLISHED ilanda farklı scale ile aynı latitude gönderilirse hata vermez")
    void publishedSameLatitudeDifferentScaleAllowed() {
        Listing listing = newDraft(true, true);
        listing.publish(AVAILABLE_STOCK, Instant.now());

        var changed = listing.updateLocation(
                "İzmir", "Bornova", "Adres",
                new BigDecimal("38.45"), new BigDecimal("27.2"));

        assertThat(changed).isEmpty();
    }

    @Test
    @DisplayName("TC-LST-24: PUBLISHED ilanın son fotoğrafı silinemez (PHOTO_REQUIRED)")
    void publishedRemoveLastPhotoThrowsConflict() {
        Listing listing = newDraft(true, true);
        listing.publish(AVAILABLE_STOCK, Instant.now());

        assertThatThrownBy(() -> listing.removePhoto(1L))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("PHOTO_REQUIRED");
    }

    @Test
    @DisplayName("TC-LST-25: CLOSED ilana fotoğraf ve belge eklenemez (INVALID_STATE_TRANSITION)")
    void closedAddPhotoAndDocumentThrowsConflict() {
        Listing listing = newDraft(true, true);
        listing.transitionTo(ListingLifecycle.CLOSED);

        assertThatThrownBy(() -> listing.addPhoto(9002L))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("INVALID_STATE_TRANSITION");
        assertThatThrownBy(() -> listing.addDocument(9003L, DocType.MILL_CERTIFICATE))
                .isInstanceOf(ConflictException.class)
                .extracting("code").isEqualTo("INVALID_STATE_TRANSITION");
    }
}
