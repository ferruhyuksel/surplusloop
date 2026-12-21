package com.surplusloop.e2e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

/**
 * TC-E2E-01..02 — uçtan uca pazaryeri akışı.
 * İlk test bugün çalışan modüllerle (ilan → yayın → rezervasyon → kabul → stok → pano → audit) koşar.
 * İkinci test anlaşma/teslimat/komisyon (Furkan) ve kayıtlı arama/bildirim (Polat) dahil tam akışı doğrular.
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
    @DisplayName("TC-E2E-02: tam akış — kayıtlı arama, anlaşma, teslimat, tamamlama, komisyon FINAL, ilan SOLD, pano, audit, bildirim")
    void fullFlowWithAgreementAndDelivery() throws Exception {
        // 1) Alıcı, ilan yayınlanmadan önce kayıtlı arama oluşturur
        mvc.perform(post("/api/saved-searches").with(asUser(BUYER1, "BUYER")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ø16 B500C\",\"diameterMm\":16,\"steelGrade\":\"B500C\"}"))
                .andExpect(status().isCreated());

        // 2) İlan yayınlanır -> eşleşme bildirimi (asenkron)
        long listing = createPublishedListing(SELLER);
        assertThat(awaitNotification(BUYER1, "BUYER", "LISTING_MATCH")).as("LISTING_MATCH bildirimi").isTrue();

        // 3) Tüm stok rezerve edilir ve kabul edilir
        long reservation = reserveAndAccept(listing, BUYER1, SELLER, "10.000");

        // 4) Öner -> onayla: AGREED, rezervasyon CONVERTED, stok reserved -> sold
        long agreement = propose(reservation, SELLER);
        confirm(agreement, BUYER1);
        mvc.perform(get("/api/agreements/" + agreement).with(asUser(BUYER1, "BUYER")))
                .andExpect(jsonPath("$.status").value("AGREED"))
                .andExpect(jsonPath("$.totalAmountTry").value(210000.0));
        assertThat(jdbc.queryForObject("SELECT status FROM reservations WHERE id = ?", String.class, reservation))
                .isEqualTo("CONVERTED");
        mvc.perform(get("/api/stocks/" + listing))
                .andExpect(jsonPath("$.reservedTon").value(0.0))
                .andExpect(jsonPath("$.soldTon").value(10.0))
                .andExpect(jsonPath("$.availableTon").value(0.0));
        mvc.perform(get("/api/listings/" + listing))
                .andExpect(jsonPath("$.displayStatus").value("SOLD"));

        // 5) Teslimat planla -> kanıt yükle -> teslim et -> tamamla
        scheduleAndDeliver(agreement, SELLER, "10.000");
        mvc.perform(get("/api/agreements/" + agreement).with(asUser(SELLER, "SELLER")))
                .andExpect(jsonPath("$.status").value("DELIVERED"));
        mvc.perform(post("/api/agreements/" + agreement + "/complete").with(asUser(BUYER1, "BUYER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.commissionStatus").value("FINAL"));

        // 6) Komisyon FINAL: admin listesinde bu anlaşma var
        String commissions = mvc.perform(get("/api/admin/commissions").param("status", "FINAL")
                        .with(asUser(ADMIN, "ADMIN")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        boolean found = false;
        for (var c : json.readTree(commissions)) found |= c.get("agreementId").asLong() == agreement;
        assertThat(found).as("FINAL komisyon kaydı").isTrue();

        // 7) Satıcı panosu: tamamlanan işlem ve ciro
        mvc.perform(get("/api/dashboard/seller").with(asUser(SELLER, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedDeals").value(1))
                .andExpect(jsonPath("$.completedRevenueTry").value(210000.0));

        // 8) Audit: anlaşma durum geçmişi
        String audit = mvc.perform(get("/api/audit/AGREEMENT/" + agreement).with(asUser(SELLER, "SELLER")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        java.util.List<String> statuses = new java.util.ArrayList<>();
        for (var h : json.readTree(audit)) statuses.add(h.get("toStatus").asText());
        assertThat(statuses).contains("PROPOSED", "AGREED", "DELIVERY_SCHEDULED", "DELIVERED", "COMPLETED");

        // 9) Bildirimler: iki tarafa da ilgili olaylar düşmüş
        assertThat(awaitNotification(BUYER1, "BUYER", "AGREEMENT_PROPOSED")).isTrue();
        assertThat(awaitNotification(BUYER1, "BUYER", "TRANSACTION_COMPLETED")).isTrue();
        assertThat(awaitNotification(SELLER, "SELLER", "AGREEMENT_CONFIRMED")).isTrue();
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
