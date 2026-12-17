package com.surplusloop.reservation;

import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TC-RSV-11..15 — {@code ReservationController} REST, yetki, validasyon ve yaşam döngüsü entegrasyon testleri.
 */
@Sql("/sql/emircan/reservation-fixture.sql")
class ReservationControllerIT extends AbstractIntegrationTest {

    @Test
    void createReservationReturns201UpdatesStockAndRecordsAudit() throws Exception {
        String body = """
                {"quantityTon": 3.500, "buyerNote": "Şantiye sevkiyatı için"}
                """;

        mvc.perform(post("/api/listings/401/reservations")
                        .with(asUser(402, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.listingId").value(401))
                .andExpect(jsonPath("$.buyerId").value(402))
                .andExpect(jsonPath("$.sellerId").value(401))
                .andExpect(jsonPath("$.quantityTon").value(3.5))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.expiresAt").isNotEmpty())
                .andExpect(jsonPath("$.allowedActions", hasItem("CANCEL")));

        // Stok 10 -> 3.5 rezerve, 6.5 müsait olmalı
        mvc.perform(get("/api/stocks/401"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservedTon").value(3.5))
                .andExpect(jsonPath("$.availableTon").value(6.5));

        Integer auditCount = jdbc.queryForObject(
                "SELECT count(*) FROM status_history WHERE entity_type = 'RESERVATION' AND to_status = 'PENDING'",
                Integer.class);
        assertThat(auditCount).isEqualTo(1);
    }

    @Test
    void createReservationRejectsUnauthorizedOwnListingSuspendedAndRuleViolations() throws Exception {
        String validBody = """
                {"quantityTon": 3.000, "buyerNote": "Not"}
                """;

        // 401: giriş yok
        mvc.perform(post("/api/listings/401/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isUnauthorized());

        // 400: miktar geçersiz
        mvc.perform(post("/api/listings/401/reservations")
                        .with(asUser(402, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantityTon": 0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

        // 403: kendi ilanı (R1)
        mvc.perform(post("/api/listings/401/reservations")
                        .with(asUser(401, "BUYER", "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("OWN_LISTING"));

        // 403: askıda kullanıcı (R5)
        mvc.perform(post("/api/listings/401/reservations")
                        .with(asUser(404, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCOUNT_SUSPENDED"));

        // 409: min sipariş altı (R2 — min 2.000)
        mvc.perform(post("/api/listings/401/reservations")
                        .with(asUser(402, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantityTon": 1.500}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("BELOW_MIN_ORDER"));

        // 409: stok yetersiz (R2 — müsait 10.000)
        mvc.perform(post("/api/listings/401/reservations")
                        .with(asUser(402, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantityTon": 12.000}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_QUANTITY"));

        // 409: DRAFT ilan (R3)
        mvc.perform(post("/api/listings/404/reservations")
                        .with(asUser(402, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("LISTING_NOT_AVAILABLE"));

        // 409: aynı alıcı + aynı ilanda ikinci aktif rezervasyon (R4 — 451 zaten PENDING)
        mvc.perform(post("/api/listings/402/reservations")
                        .with(asUser(402, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"quantityTon": 1.000}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_ACTIVE_RESERVATION"));
    }

    @Test
    void sellerAcceptsAndPartyCancelsReleasingStock() throws Exception {
        // Başka satıcı kabul edemez -> 403
        mvc.perform(post("/api/reservations/451/accept").with(asUser(406, "SELLER")))
                .andExpect(status().isForbidden());

        // İlan sahibi (401) 451'i kabul eder -> ACCEPTED
        mvc.perform(post("/api/reservations/451/accept").with(asUser(401, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andExpect(jsonPath("$.allowedActions", hasItem("CREATE_AGREEMENT")));

        // Alıcı (402) kabul edilmiş rezervasyonu iptal eder -> CANCELLED, stok iade (402: 2 -> 0)
        mvc.perform(post("/api/reservations/451/cancel")
                        .with(asUser(402, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"reason": "Teslimat planı değişti"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"))
                .andExpect(jsonPath("$.decisionReason").value("Teslimat planı değişti"));

        mvc.perform(get("/api/stocks/402"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservedTon").value(0.0))
                .andExpect(jsonPath("$.availableTon").value(5.0));
    }

    @Test
    void sellerRejectRequiresReasonAndReleasesStock() throws Exception {
        // Gerekçesiz ret -> 400
        mvc.perform(post("/api/reservations/451/reject")
                        .with(asUser(401, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"reason": "   "}
                                """))
                .andExpect(status().isBadRequest());

        // Gerekçeli ret -> 200 & stok iade
        mvc.perform(post("/api/reservations/451/reject")
                        .with(asUser(401, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"reason": "Fiyat güncellenecek"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("REJECTED"))
                .andExpect(jsonPath("$.decisionReason").value("Fiyat güncellenecek"));

        mvc.perform(get("/api/stocks/402"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reservedTon").value(0.0));
    }

    @Test
    void listMineIncomingAndDetailEnforceOwnershipAndFilters() throws Exception {
        mvc.perform(get("/api/reservations/mine?status=PENDING").with(asUser(402, "BUYER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(451));

        mvc.perform(get("/api/reservations/incoming?listingId=403&status=ACCEPTED").with(asUser(401, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].id").value(452));

        // Taraf olmayan detay göremez (403), ADMIN görebilir (200)
        mvc.perform(get("/api/reservations/451").with(asUser(403, "BUYER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/reservations/451").with(asUser(405, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(451));
    }
}
