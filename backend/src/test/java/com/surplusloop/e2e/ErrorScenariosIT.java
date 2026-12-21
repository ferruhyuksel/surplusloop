package com.surplusloop.e2e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.surplusloop.reservation.application.ReservationExpiryScheduler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

/** TC-E2E-04..07 — hata senaryoları (Bölüm 12.2-D). */
@Sql("/sql/yusuf/e2e-fixture.sql")
class ErrorScenariosIT extends E2eSupport {

    @Autowired ReservationExpiryScheduler scheduler;

    @Test
    @DisplayName("TC-E2E-04: akış ortasında askıya alınan alıcı yeni rezervasyon yapamaz (403 ACCOUNT_SUSPENDED)")
    void suspendedBuyerCannotReserve() throws Exception {
        long listing = createPublishedListing(SELLER);
        reserve(listing, BUYER1, "2.000");

        mvc.perform(patch("/api/admin/users/" + BUYER1 + "/status").with(asUser(ADMIN, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SUSPENDED\"}"))
                .andExpect(status().isOk());

        mvc.perform(post("/api/listings/" + listing + "/reservations").with(asUser(BUYER1, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantityTon\": 2.000}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCOUNT_SUSPENDED"));
    }

    @Test
    @DisplayName("TC-E2E-05: süresi dolan rezervasyon kabul edilemez ve stok geri döner")
    void expiredReservationCannotBeAccepted() throws Exception {
        long listing = createPublishedListing(SELLER);
        long r = reserve(listing, BUYER1, "5.000");
        jdbc.update("UPDATE reservations SET expires_at = now() - interval '1 minute' WHERE id = ?", r);

        assertThat(scheduler.expireDueReservations()).isEqualTo(1);

        mvc.perform(post("/api/reservations/" + r + "/accept").with(asUser(SELLER, "SELLER")))
                .andExpect(status().isConflict());
        assertThat(jdbc.queryForObject("SELECT reserved_ton FROM listing_stocks WHERE listing_id = ?",
                java.math.BigDecimal.class, listing)).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("TC-E2E-06: iptal edilen rezervasyonun miktarı başka alıcı tarafından tekrar rezerve edilebilir")
    void cancelledQuantityCanBeReservedAgain() throws Exception {
        long listing = createPublishedListing(SELLER);
        long r = reserve(listing, BUYER1, "6.000");
        mvc.perform(post("/api/reservations/" + r + "/cancel").with(asUser(BUYER1, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"Vazgeçtim\"}"))
                .andExpect(status().isOk());
        reserve(listing, BUYER2, "10.000");   // tüm stok yeniden müsait
    }

    @Test
    @DisplayName("TC-E2E-07a: süresi dolan rezervasyondan anlaşma önerilemez (409 RESERVATION_NOT_ACCEPTED)")
    void cannotProposeFromExpiredReservation() throws Exception {
        long listing = createPublishedListing(SELLER);
        long r = reserveAndAccept(listing, BUYER1, SELLER, "4.000");
        jdbc.update("UPDATE reservations SET expires_at = now() - interval '1 minute' WHERE id = ?", r);
        scheduler.expireDueReservations();

        mvc.perform(post("/api/reservations/" + r + "/agreement").with(asUser(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unitPriceTry\":21000.00,\"deliveryMethod\":\"SELLER_DELIVERS\","
                                + "\"deliveryAddress\":\"İzmir\",\"plannedDeliveryDate\":\""
                                + java.time.LocalDate.now().plusDays(3) + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("RESERVATION_NOT_ACCEPTED"));
    }

    @Test
    @DisplayName("TC-E2E-07b: AGREED anlaşma iptal edilince stok döner, komisyon VOIDED, miktar başka alıcıya rezerve edilebilir")
    void cancelAgreedRestoresStockAndAllowsRebooking() throws Exception {
        // Kısmi miktar (4/10 t): ilan satıldı olarak kapanmaz. Tamamı satılan ilanın iptalden sonra
        // yeniden açılmaması ayrı bir bulgudur (docs/test-report/yusuf.md, bulgu #4).
        long listing = createPublishedListing(SELLER);
        long r = reserveAndAccept(listing, BUYER1, SELLER, "4.000");
        long agreement = propose(r, SELLER);
        confirm(agreement, BUYER1);
        mvc.perform(get("/api/stocks/" + listing)).andExpect(jsonPath("$.soldTon").value(4.0));

        mvc.perform(post("/api/agreements/" + agreement + "/cancel").with(asUser(BUYER1, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"Proje iptal edildi\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.commissionStatus").value("VOIDED"));

        mvc.perform(get("/api/stocks/" + listing))
                .andExpect(jsonPath("$.soldTon").value(0.0))
                .andExpect(jsonPath("$.availableTon").value(10.0));
        reserve(listing, BUYER2, "10.000");   // aynı miktarı başka alıcı alabiliyor
    }

    @Test
    @DisplayName("TC-E2E-07c: teslim edilmiş (DELIVERED) anlaşma iptal edilemez (409)")
    void cannotCancelAfterDelivery() throws Exception {
        long listing = createPublishedListing(SELLER);
        long r = reserveAndAccept(listing, BUYER1, SELLER, "10.000");
        long agreement = propose(r, SELLER);
        confirm(agreement, BUYER1);
        scheduleAndDeliver(agreement, SELLER, "10.000");

        mvc.perform(post("/api/agreements/" + agreement + "/cancel").with(asUser(BUYER1, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"Geç kaldı\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("TC-E2E-07d: aynı rezervasyona ikinci öneri yapılamaz (409 ACTIVE_AGREEMENT_EXISTS)")
    void secondProposalRejected() throws Exception {
        long listing = createPublishedListing(SELLER);
        long r = reserveAndAccept(listing, BUYER1, SELLER, "4.000");
        propose(r, SELLER);

        mvc.perform(post("/api/reservations/" + r + "/agreement").with(asUser(SELLER, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"unitPriceTry\":21000.00,\"deliveryMethod\":\"SELLER_DELIVERS\","
                                + "\"deliveryAddress\":\"İzmir\",\"plannedDeliveryDate\":\""
                                + java.time.LocalDate.now().plusDays(3) + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ACTIVE_AGREEMENT_EXISTS"));
    }
}
