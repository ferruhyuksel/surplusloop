package com.surplusloop.agreement.api;

import com.surplusloop.agreement.domain.AgreementStatus;
import com.surplusloop.agreement.infrastructure.SaleAgreementRepository;
import com.surplusloop.commission.infrastructure.CommissionRecordRepository;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql("/sql/furkan/agreement-fixture.sql")
class AgreementRollbackIT extends AbstractIntegrationTest {

    @Autowired
    private SaleAgreementRepository agreementRepository;

    @Autowired
    private CommissionRecordRepository commissionRecordRepository;

    @Autowired
    private StockService stockService;

    @Test
    void confirmRollsBackCompletelyWhenMarkConvertedFails() throws Exception {
        String proposeBody = """
                {
                  "unitPriceTry": 21000.00,
                  "deliveryMethod": "BUYER_PICKUP",
                  "plannedDeliveryDate": "%s"
                }
                """.formatted(LocalDate.now().plusDays(2));

        String proposedJson = mvc.perform(post("/api/reservations/511/agreement")
                        .with(asUser(511, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(proposeBody))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        long agreementId = json.readTree(proposedJson).get("id").asLong();

        jdbc.update("UPDATE reservations SET status = 'EXPIRED' WHERE id = 511");

        mvc.perform(post("/api/agreements/" + agreementId + "/confirm").with(asUser(512, "BUYER")))
                .andExpect(status().isConflict());

        var agreement = agreementRepository.findById(agreementId).orElseThrow();
        assertThat(agreement.getStatus()).isEqualTo(AgreementStatus.PROPOSED);
        assertThat(commissionRecordRepository.findByAgreementId(agreementId)).isEmpty();
        assertThat(stockService.get(511L).soldTon()).isEqualByComparingTo("0.000");
    }
}
