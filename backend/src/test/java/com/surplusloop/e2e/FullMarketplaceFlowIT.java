package com.surplusloop.e2e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

/**
 * TC-E2E-01..02 — uçtan uca pazaryeri akışı.
 * İlk test bugün çalışan modüllerle (ilan → yayın → rezervasyon → kabul → stok → pano → audit) koşar.
 * İkinci test anlaşma/teslimat/komisyon (Furkan) ve arama/bildirim (Polat) modülleri develop'a girince açılacak.
 */
@Sql("/sql/yusuf/e2e-fixture.sql")
class FullMarketplaceFlowIT extends E2eSupport {

    @Test
    @DisplayName("TC-E2E-01: ilan -> yayın -> iki alıcı rezerve -> kabul -> stok, pano ve audit tutarlı")
    void listingToAcceptedReservation() throws Exception {
        long listing = createPublishedListing(SELLER);

        long r1 = reserve(listing, BUYER1, "6.000");
        // İkinci alıcı 6 ton isterse yalnızca 4 ton müsait -> 409
        mvc.perform(post("/api/listings/" + listing + "/reservations").with(asUser(BUYER2, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantityTon\": 6.000}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_QUANTITY"));
        reserve(listing, BUYER2, "4.000");

        mvc.perform(get("/api/stocks/" + listing))
                .andExpect(jsonPath("$.reservedTon").value(6.0 + 4.0))
                .andExpect(jsonPath("$.availableTon").value(0.0));

        mvc.perform(post("/api/reservations/" + r1 + "/accept").with(asUser(SELLER, "SELLER")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ACCEPTED"));

        // Satıcı panosu
        mvc.perform(get("/api/dashboard/seller").with(asUser(SELLER, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeListings").value(1))
                .andExpect(jsonPath("$.reservedTon").value(10.0))
                .andExpect(jsonPath("$.pendingReservations").value(1));        // r1 kabul edildi, r2 bekliyor
        // Alıcı panosu
        mvc.perform(get("/api/dashboard/buyer").with(asUser(BUYER1, "BUYER")))
                .andExpect(jsonPath("$.activeReservations").value(1));
        // Admin panosu: ilan RESERVED görünür
        mvc.perform(get("/api/admin/dashboard").with(asUser(ADMIN, "ADMIN")))
                .andExpect(jsonPath("$.listingsByStatus.RESERVED").value(1))
                .andExpect(jsonPath("$.userCount").value(5));

        // Audit: ilan yayını + 2 rezervasyon oluşturma + 1 kabul kaydı var
        Integer listingAudit = jdbc.queryForObject(
                "SELECT count(*) FROM status_history WHERE entity_type='LISTING' AND entity_id=?", Integer.class, listing);
        Integer reservationAudit = jdbc.queryForObject(
                "SELECT count(*) FROM status_history WHERE entity_type='RESERVATION' AND to_status IN ('PENDING','ACCEPTED')",
                Integer.class);
        assertThat(listingAudit).isGreaterThanOrEqualTo(1);
        assertThat(reservationAudit).isEqualTo(3);
    }

    @Test
    @Disabled("Furkan (agreement/commission) ve Polat (search/notification) develop'a girince açılacak — Bölüm 12.2-D")
    @DisplayName("TC-E2E-02: tam akış — anlaşma, teslimat, tamamlama, komisyon FINAL, ilan SOLD, bildirim")
    void fullFlowWithAgreementAndDelivery() throws Exception {
        // 1) ilan + yayın  2) alıcı kayıtlı arama -> eşleşme bildirimi  3) rezerve + kabul
        // 4) POST /api/agreements (öner) -> confirm -> schedule-delivery -> deliver -> complete
        // 5) stok sold, ilan SOLD, komisyon FINAL, /api/dashboard güncel, status_history kayıtları
        assertThat(get("/api/agreements")).isNotNull();
    }

    @Test
    @DisplayName("TC-E2E-03: ilan sahibi olmayan satıcı rezervasyonu kabul edemez; yanıt listeleri boş sızdırmaz")
    void foreignSellerCannotAccept() throws Exception {
        long listing = createPublishedListing(SELLER);
        long r = reserve(listing, BUYER1, "3.000");
        mvc.perform(post("/api/reservations/" + r + "/accept").with(asUser(SELLER2, "SELLER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/reservations/incoming").with(asUser(SELLER2, "SELLER")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content", hasSize(0)));
    }
}
