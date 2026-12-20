package com.surplusloop.dashboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.surplusloop.support.AbstractIntegrationTest;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;

/** TC-DSH-07..12 — yetkilendirme, kapsam ve CSV (FR-DSH-01/02, NFR-SEC-01). */
@Sql("/sql/yusuf/dashboard-fixture.sql")
class DashboardControllerIT extends AbstractIntegrationTest {

    @Test
    void sellerDashboardReturnsOwnData() throws Exception {
        mvc.perform(get("/api/dashboard/seller").with(asUser(601, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeListings").value(1))
                .andExpect(jsonPath("$.completedDeals").value(1))
                .andExpect(jsonPath("$.recentDeals", hasSize(2)));
    }

    @Test
    void sellerSeesOnlyOwnListings() throws Exception {
        // 605'in tek ilanı 604 (RESERVED); 601'in verisi sızmamalı
        mvc.perform(get("/api/dashboard/seller").with(asUser(605, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedDeals").value(0))
                .andExpect(jsonPath("$.recentDeals", hasSize(0)));
    }

    @Test
    void buyerDashboardReturnsOwnData() throws Exception {
        mvc.perform(get("/api/dashboard/buyer").with(asUser(602, "BUYER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeReservations").value(1))
                .andExpect(jsonPath("$.savedSearches").value(1))
                .andExpect(jsonPath("$.unreadNotifications").value(1));
    }

    @Test
    void buyerCannotOpenAdminDashboardOrSellerDashboard() throws Exception {
        mvc.perform(get("/api/admin/dashboard").with(asUser(602, "BUYER"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/reports/transactions.csv").with(asUser(602, "BUYER"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/dashboard/seller").with(asUser(602, "BUYER"))).andExpect(status().isForbidden());
    }

    @Test
    void anonymousGets401() throws Exception {
        mvc.perform(get("/api/dashboard/buyer")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/dashboard")).andExpect(status().isUnauthorized());
    }

    @Test
    void adminDashboardReturnsPlatformStats() throws Exception {
        mvc.perform(get("/api/admin/dashboard").with(asUser(603, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userCount").value(5))
                .andExpect(jsonPath("$.gmvTry").value(142000.0))
                .andExpect(jsonPath("$.listingsByStatus.AVAILABLE").value(1))
                .andExpect(jsonPath("$.monthly", hasSize(12)));
    }

    @Test
    void csvHasBomHeaderRowsAndTotals() throws Exception {
        byte[] body = mvc.perform(get("/api/admin/reports/transactions.csv").with(asUser(603, "ADMIN")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsByteArray();

        assertThat(body[0]).isEqualTo((byte) 0xEF);           // UTF-8 BOM
        String csv = new String(body, StandardCharsets.UTF_8);
        assertThat(csv).contains("Anlaşma No;Tarih;Satıcı");
        assertThat(csv).contains("Dash Alıcı Ltd.").contains("Yusuf Demir A.Ş.");
        assertThat(csv).contains("TOPLAM").contains("142000,00").contains("4260,00");
    }

    @Test
    void csvRejectsInvertedRange() throws Exception {
        mvc.perform(get("/api/admin/reports/transactions.csv?from=2026-12-31&to=2026-01-01").with(asUser(603, "ADMIN")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
