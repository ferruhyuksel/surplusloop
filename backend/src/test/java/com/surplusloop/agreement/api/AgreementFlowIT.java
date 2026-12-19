package com.surplusloop.agreement.api;

import com.surplusloop.commission.domain.CommissionRecordStatus;
import com.surplusloop.commission.infrastructure.CommissionRecordRepository;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql("/sql/furkan/agreement-fixture.sql")
class AgreementFlowIT extends AbstractIntegrationTest {

    @Autowired
    private CommissionRecordRepository commissionRecordRepository;

    @Autowired
    private StockService stockService;

    @Test
    void fullAgreementLifecycleFromProposeToComplete() throws Exception {
        String proposeBody = """
                {
                  "unitPriceTry": 20500.00,
                  "deliveryMethod": "SELLER_DELIVERS",
                  "deliveryAddress": "Bornova Santiyesi, Izmir",
                  "plannedDeliveryDate": "%s",
                  "terms": "Kantar fisi ile teslim"
                }
                """.formatted(LocalDate.now().plusDays(3));

        String proposedJson = mvc.perform(post("/api/reservations/511/agreement")
                        .with(asUser(511, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(proposeBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PROPOSED"))
                .andExpect(jsonPath("$.totalAmountTry").value(82000.00))
                .andExpect(jsonPath("$.commissionAmountTry").value(2460.00))
                .andReturn().getResponse().getContentAsString();

        long agreementId = json.readTree(proposedJson).get("id").asLong();

        mvc.perform(get("/api/agreements/" + agreementId).with(asUser(513, "BUYER")))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/agreements/" + agreementId + "/confirm").with(asUser(512, "BUYER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AGREED"))
                .andExpect(jsonPath("$.commissionStatus").value("ESTIMATED"));

        var stockAfterConfirm = stockService.get(511L);
        assertThat(stockAfterConfirm.reservedTon()).isEqualByComparingTo("0.000");
        assertThat(stockAfterConfirm.soldTon()).isEqualByComparingTo("4.000");

        String scheduleBody = """
                {
                  "scheduledDate": "%s",
                  "carrierName": "Ege Nakliyat",
                  "vehiclePlate": "35 ABC 123"
                }
                """.formatted(LocalDate.now().plusDays(2));

        mvc.perform(post("/api/agreements/" + agreementId + "/schedule-delivery")
                        .with(asUser(511, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(scheduleBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERY_SCHEDULED"))
                .andExpect(jsonPath("$.delivery.vehiclePlate").value("35 ABC 123"));

        String deliverBody = """
                {
                  "deliveredQuantityTon": 4.000,
                  "receiverName": "Ayse Kaya",
                  "proofFileId": 511,
                  "notes": "Eksiksiz teslim"
                }
                """;

        mvc.perform(post("/api/agreements/" + agreementId + "/deliver")
                        .with(asUser(511, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deliverBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));

        mvc.perform(post("/api/agreements/" + agreementId + "/cancel")
                        .with(asUser(512, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Gec kaldi\"}"))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/agreements/" + agreementId + "/complete").with(asUser(512, "BUYER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.commissionStatus").value("FINAL"));

        var record = commissionRecordRepository.findByAgreementId(agreementId).orElseThrow();
        assertThat(record.getStatus()).isEqualTo(CommissionRecordStatus.FINAL);

        mvc.perform(get("/api/agreements/mine").param("role", "BUYER").with(asUser(512, "BUYER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void cancellingAgreedAgreementRevertsStockAndVoidsCommission() throws Exception {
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

        mvc.perform(post("/api/agreements/" + agreementId + "/confirm").with(asUser(512, "BUYER")))
                .andExpect(status().isOk());

        mvc.perform(post("/api/agreements/" + agreementId + "/cancel")
                        .with(asUser(512, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Proje iptal edildi\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.commissionStatus").value("VOIDED"));

        var stockAfterCancel = stockService.get(511L);
        assertThat(stockAfterCancel.soldTon()).isEqualByComparingTo("0.000");
        assertThat(stockAfterCancel.availableTon()).isEqualByComparingTo("10.000");

        var record = commissionRecordRepository.findByAgreementId(agreementId).orElseThrow();
        assertThat(record.getStatus()).isEqualTo(CommissionRecordStatus.VOIDED);
    }
}
