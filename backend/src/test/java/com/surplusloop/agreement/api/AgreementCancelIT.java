package com.surplusloop.agreement.api;

import com.surplusloop.commission.domain.CommissionRecordStatus;
import com.surplusloop.commission.infrastructure.CommissionRecordRepository;
import com.surplusloop.contracts.events.TransactionCancelledEvent;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Sql("/sql/furkan/agreement-fixture.sql")
@RecordApplicationEvents
class AgreementCancelIT extends AbstractIntegrationTest {

    @Autowired
    private CommissionRecordRepository commissionRecordRepository;

    @Autowired
    private StockService stockService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ApplicationEvents applicationEvents;

    private long proposeAgreement() throws Exception {
        String body = """
                {
                  "unitPriceTry": 21000.00,
                  "deliveryMethod": "BUYER_PICKUP",
                  "plannedDeliveryDate": "%s",
                  "terms": "Test kosullari"
                }
                """.formatted(LocalDate.now().plusDays(3));

        String response = mvc.perform(post("/api/reservations/511/agreement")
                        .with(asUser(511, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }

    private void confirmAgreement(long agreementId) throws Exception {
        mvc.perform(post("/api/agreements/" + agreementId + "/confirm").with(asUser(512, "BUYER")))
                .andExpect(status().isOk());
    }

    private void scheduleDelivery(long agreementId) throws Exception {
        String body = """
                {
                  "scheduledDate": "%s",
                  "carrierName": "Ege Nakliyat",
                  "vehiclePlate": "35 ABC 123"
                }
                """.formatted(LocalDate.now().plusDays(2));

        mvc.perform(post("/api/agreements/" + agreementId + "/schedule-delivery")
                        .with(asUser(511, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    private void recordDelivery(long agreementId) throws Exception {
        String body = """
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
                        .content(body))
                .andExpect(status().isOk());
    }

    @Test
    void cancelFromProposedKeepsReservationAcceptedAndStockUnchanged() throws Exception {
        long agreementId = proposeAgreement();

        mvc.perform(post("/api/agreements/" + agreementId + "/cancel")
                        .with(asUser(511, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Fiyat revizyonu gerekiyor\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        String reservationStatus = jdbcTemplate.queryForObject(
                "SELECT status FROM reservations WHERE id = 511", String.class);
        assertThat(reservationStatus).isEqualTo("ACCEPTED");

        var stock = stockService.get(511L);
        assertThat(stock.reservedTon()).isEqualByComparingTo("4.000");
        assertThat(stock.soldTon()).isEqualByComparingTo("0.000");

        assertThat(commissionRecordRepository.findByAgreementId(agreementId)).isEmpty();

        String auditBody = mvc.perform(get("/api/audit/AGREEMENT/" + agreementId).with(asUser(511, "SELLER")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(auditBody).contains("CANCELLED");

        assertThat(applicationEvents.stream(TransactionCancelledEvent.class))
                .anyMatch(e -> e.agreementId().equals(agreementId)
                        && e.reason().equals("Fiyat revizyonu gerekiyor"));
    }

    @Test
    void cancelFromDeliveryScheduledRevertsStockAndVoidsCommission() throws Exception {
        long agreementId = proposeAgreement();
        confirmAgreement(agreementId);
        scheduleDelivery(agreementId);

        mvc.perform(post("/api/agreements/" + agreementId + "/cancel")
                        .with(asUser(511, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Nakliye iptal oldu\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.commissionStatus").value("VOIDED"));

        var stock = stockService.get(511L);
        assertThat(stock.soldTon()).isEqualByComparingTo("0.000");
        assertThat(stock.availableTon()).isEqualByComparingTo("10.000");

        var record = commissionRecordRepository.findByAgreementId(agreementId).orElseThrow();
        assertThat(record.getStatus()).isEqualTo(CommissionRecordStatus.VOIDED);

        String auditBody = mvc.perform(get("/api/audit/AGREEMENT/" + agreementId).with(asUser(512, "BUYER")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(auditBody).contains("CANCELLED");

        assertThat(applicationEvents.stream(TransactionCancelledEvent.class))
                .anyMatch(e -> e.agreementId().equals(agreementId));
    }

    @Test
    void cancelFromDeliveredReturnsConflictAndLeavesStateUnchanged() throws Exception {
        long agreementId = proposeAgreement();
        confirmAgreement(agreementId);
        scheduleDelivery(agreementId);
        recordDelivery(agreementId);

        String err = mvc.perform(post("/api/agreements/" + agreementId + "/cancel")
                        .with(asUser(512, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Teslim sonrasi iptal denemesi\"}"))
                .andExpect(status().isConflict())
                .andReturn().getResponse().getContentAsString();
        assertThat(err).contains("INVALID_STATE_TRANSITION");

        mvc.perform(get("/api/agreements/" + agreementId).with(asUser(512, "BUYER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));

        var stock = stockService.get(511L);
        assertThat(stock.soldTon()).isEqualByComparingTo("4.000");
        assertThat(commissionRecordRepository.findByAgreementId(agreementId).orElseThrow().getStatus())
                .isEqualTo(CommissionRecordStatus.ESTIMATED);
    }

    @Test
    void cancelFromCompletedReturnsConflict() throws Exception {
        long agreementId = proposeAgreement();
        confirmAgreement(agreementId);
        scheduleDelivery(agreementId);
        recordDelivery(agreementId);

        mvc.perform(post("/api/agreements/" + agreementId + "/complete").with(asUser(512, "BUYER")))
                .andExpect(status().isOk());

        mvc.perform(post("/api/agreements/" + agreementId + "/cancel")
                        .with(asUser(511, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Tamamlanan islem iptali\"}"))
                .andExpect(status().isConflict());

        assertThat(commissionRecordRepository.findByAgreementId(agreementId).orElseThrow().getStatus())
                .isEqualTo(CommissionRecordStatus.FINAL);
    }

    @Test
    void cancelWithoutReasonReturnsBadRequest() throws Exception {
        long agreementId = proposeAgreement();

        mvc.perform(post("/api/agreements/" + agreementId + "/cancel")
                        .with(asUser(512, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void cancelByOutsiderReturnsForbidden() throws Exception {
        long agreementId = proposeAgreement();

        mvc.perform(post("/api/agreements/" + agreementId + "/cancel")
                        .with(asUser(513, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reason\":\"Yetkisiz iptal denemesi\"}"))
                .andExpect(status().isForbidden());
    }
}
