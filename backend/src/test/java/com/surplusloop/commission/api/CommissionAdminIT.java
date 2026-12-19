package com.surplusloop.commission.api;

import com.surplusloop.commission.infrastructure.CommissionRecordRepository;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql("/sql/furkan/commission-fixture.sql")
class CommissionAdminIT extends AbstractIntegrationTest {

    @Autowired
    private CommissionRecordRepository recordRepository;

    @Test
    void previewIsPublicAndValidatesAmount() throws Exception {
        mvc.perform(get("/api/commission/preview").param("amount", "100000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amountTry").value(3000.00))
                .andExpect(jsonPath("$.strategyType").value("PERCENTAGE"))
                .andExpect(jsonPath("$.payer").value("SELLER"));

        mvc.perform(get("/api/commission/preview").param("amount", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminEndpointsRejectUnauthorizedAndNonAdminUsers() throws Exception {
        mvc.perform(get("/api/admin/commission-config"))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/admin/commission-config").with(asUser(502, "BUYER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void changingActiveConfigAppliesToNewPreviewsWithoutModifyingPastRecords() throws Exception {
        String tieredBody = """
                {
                  "strategyType": "TIERED",
                  "payer": "SELLER",
                  "parameters": {
                    "tiers": [
                      {"upTo": 100000, "rate": 0.04},
                      {"upTo": 500000, "rate": 0.03},
                      {"upTo": null,   "rate": 0.02}
                    ]
                  }
                }
                """;

        mvc.perform(post("/api/admin/commission-config")
                        .with(asUser(500, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tieredBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.strategyType").value("TIERED"))
                .andExpect(jsonPath("$.active").value(true));

        mvc.perform(get("/api/commission/preview").param("amount", "80000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amountTry").value(3200.00))
                .andExpect(jsonPath("$.strategyType").value("TIERED"));

        var existingRecord = recordRepository.findByAgreementId(501L).orElseThrow();
        assertThat(existingRecord.getCommissionAmountTry()).isEqualByComparingTo("2400.00");
        assertThat(existingRecord.getStrategyType().name()).isEqualTo("PERCENTAGE");

        mvc.perform(get("/api/admin/commission-config").with(asUser(500, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active.strategyType").value("TIERED"))
                .andExpect(jsonPath("$.history.length()").value(2));
    }

    @Test
    void adminCanFilterCommissionRecordsByStatus() throws Exception {
        mvc.perform(get("/api/admin/commissions")
                        .param("status", "FINAL")
                        .with(asUser(500, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].agreementId").value(501));

        mvc.perform(get("/api/admin/commissions")
                        .param("status", "VOIDED")
                        .with(asUser(500, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
