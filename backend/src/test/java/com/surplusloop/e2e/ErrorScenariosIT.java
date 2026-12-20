package com.surplusloop.e2e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.surplusloop.reservation.application.ReservationExpiryScheduler;
import org.junit.jupiter.api.Disabled;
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
    @Disabled("Furkan agreement modülü gelince açılacak: süresi dolan rezervasyondan anlaşma önerilemez; iptal edilen anlaşma sonrası miktar tekrar rezerve edilebilir")
    @DisplayName("TC-E2E-07: anlaşma hata senaryoları")
    void agreementErrorScenarios() {
        // POST /api/agreements (EXPIRED rezervasyon) -> 409; POST /api/agreements/{id}/cancel -> stok geri
    }
}
