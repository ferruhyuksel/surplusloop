package com.surplusloop;

import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** 1. Gün Kiti kontrolü: uygulama açılıyor, tüm migration'lar çalışıyor, stub'lar ve dev kimliği hazır. */
class ContextLoadsIT extends AbstractIntegrationTest {

    @Autowired UserQueryService userQueryService;
    @Autowired ListingQueryService listingQueryService;
    @Autowired StockService stockService;

    @Test
    void allTablesFromAppendixAExist() {
        List<String> tables = jdbc.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'", String.class);
        assertThat(tables).contains(
                "companies", "users", "user_roles", "stored_files", "status_history",
                "listings", "listing_photos", "listing_documents",
                "saved_searches", "notifications",
                "listing_stocks", "reservations",
                "commission_configs", "sale_agreements", "deliveries", "commission_records");
    }

    @Test
    void defaultCommissionConfigIsActive() {
        Integer active = jdbc.queryForObject("SELECT count(*) FROM commission_configs WHERE active", Integer.class);
        assertThat(active).isEqualTo(1);
    }

    @Test
    void contractBeansAreWired() {
        assertThat(userQueryService).isNotNull();
        assertThat(listingQueryService).isNotNull();
        assertThat(stockService).isNotNull();
    }

    @Test
    void protectedEndpointWithoutIdentityReturns401ApiError() throws Exception {
        mvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.path").value("/api/users/me"));
    }

    @Test
    void devHeaderAuthenticatesRequest() throws Exception {
        // Kimlik geçer; kullanıcı DB'de olmadığı için 404 ApiError (401 değil)
        mvc.perform(get("/api/users/me").with(asUser(4, "BUYER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void swaggerIsPublic() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }
}
