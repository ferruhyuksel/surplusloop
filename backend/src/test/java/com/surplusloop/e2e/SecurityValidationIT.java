package com.surplusloop.e2e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MvcResult;

/** TC-SEC-01..08 — güvenlik ve veri doğrulama (NFR-SEC-01/02, Bölüm 12.2-D). */
@Sql("/sql/yusuf/e2e-fixture.sql")
class SecurityValidationIT extends E2eSupport {

    private int statusOf(MvcResult r) { return r.getResponse().getStatus(); }

    @Test
    @DisplayName("TC-SEC-01: kimliksiz istekler 401 döner")
    void anonymousIs401() throws Exception {
        for (String url : new String[]{"/api/listings/mine", "/api/reservations/mine", "/api/dashboard/buyer",
                "/api/admin/dashboard", "/api/admin/users"}) {
            mvc.perform(get(url)).andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/api/listings").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("TC-SEC-02: IDOR — başkasının ilanını düzenle/yayından kaldır/sil denemesi reddedilir, ilan değişmez")
    void listingIdor() throws Exception {
        long listing = createPublishedListing(SELLER);
        int[] codes = {
                statusOf(mvc.perform(put("/api/listings/" + listing).with(asUser(SELLER2, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Hacked\"}")).andReturn()),
                statusOf(mvc.perform(post("/api/listings/" + listing + "/withdraw").with(asUser(SELLER2, "SELLER"))).andReturn()),
                statusOf(mvc.perform(delete("/api/listings/" + listing).with(asUser(SELLER2, "SELLER"))).andReturn()),
        };
        for (int c : codes) assertThat(c).isIn(400, 403, 404, 409);   // asla 2xx/5xx değil
        assertThat(jdbc.queryForObject("SELECT lifecycle FROM listings WHERE id = ?", String.class, listing)).isEqualTo("PUBLISHED");
        assertThat(jdbc.queryForObject("SELECT title FROM listings WHERE id = ?", String.class, listing)).isNotEqualTo("Hacked");
    }

    @Test
    @DisplayName("TC-SEC-03: IDOR — başkasının rezervasyonunu görme/iptal etme/kabul etme reddedilir")
    void reservationIdor() throws Exception {
        long listing = createPublishedListing(SELLER);
        long r = reserve(listing, BUYER1, "3.000");

        mvc.perform(get("/api/reservations/" + r).with(asUser(BUYER2, "BUYER"))).andExpect(status().isForbidden());
        mvc.perform(post("/api/reservations/" + r + "/cancel").with(asUser(BUYER2, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"reason\":\"x\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/reservations/" + r + "/accept").with(asUser(BUYER1, "BUYER")))
                .andExpect(status().isForbidden());                 // alıcı kendi rezervasyonunu kabul edemez
    }

    @Test
    @DisplayName("TC-SEC-04: rol ihlali — BUYER admin ve satıcı uçlarına giremez")
    void roleEscalationBlocked() throws Exception {
        mvc.perform(get("/api/admin/users").with(asUser(BUYER1, "BUYER"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/dashboard").with(asUser(SELLER, "SELLER"))).andExpect(status().isForbidden());
        // Geçerli gövde ile (not: geçersiz gövdede @Valid, @PreAuthorize'dan önce 400 döner — rapora not düşüldü)
        mvc.perform(post("/api/listings").with(asUser(BUYER1, "BUYER")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Ø16 B500C Test","description":"d","diameterMm":16,"steelGrade":"B500C","lengthType":"STANDARD_12M",
                                 "materialCondition":"SURPLUS_CLEAN","hasMillCertificate":true,"totalQuantityTon":10.000,
                                 "minOrderTon":2.000,"unitPriceTry":21500.00,"city":"İzmir","district":"Bornova","ownershipDeclared":true}"""))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("TC-SEC-05: SQL enjeksiyonu denemesi parametrelerde 5xx üretmez, veri sızdırmaz")
    void sqlInjectionAttempts() throws Exception {
        createPublishedListing(SELLER);
        String payload = "' OR 1=1--";
        int s1 = statusOf(mvc.perform(get("/api/listings/mine").param("displayStatus", payload)
                .with(asUser(SELLER, "SELLER"))).andReturn());
        int s2 = statusOf(mvc.perform(get("/api/reservations/mine").param("status", payload)
                .with(asUser(BUYER1, "BUYER"))).andReturn());
        int s3 = statusOf(mvc.perform(get("/api/admin/users").param("q", payload)
                .with(asUser(ADMIN, "ADMIN"))).andReturn());
        int s4 = statusOf(mvc.perform(get("/api/admin/reports/transactions.csv").param("from", "2026-01-01'; DROP TABLE users;--")
                .with(asUser(ADMIN, "ADMIN"))).andReturn());
        assertThat(s1).isBetween(200, 499);
        assertThat(s2).isBetween(200, 499);
        assertThat(s3).isBetween(200, 499);
        assertThat(s4).isEqualTo(400);
        // tablolar sağlam
        assertThat(jdbc.queryForObject("SELECT count(*) FROM users", Integer.class)).isEqualTo(5);
    }

    @Test
    @DisplayName("TC-SEC-06: 5 MB üstü dosya 400 FILE_TOO_LARGE ile reddedilir")
    void oversizedFileRejected() throws Exception {
        long listing = createPublishedListing(SELLER);
        byte[] big = new byte[6 * 1024 * 1024];
        big[0] = (byte) 0xFF; big[1] = (byte) 0xD8; big[2] = (byte) 0xFF;
        mvc.perform(multipart("/api/listings/" + listing + "/photos")
                        .file(new MockMultipartFile("file", "big.jpg", "image/jpeg", big))
                        .with(asUser(SELLER, "SELLER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("FILE_TOO_LARGE"));
    }

    @Test
    @DisplayName("TC-SEC-07: geçersiz gövde (negatif/sıfır/aşırı miktar) 400 VALIDATION_ERROR")
    void invalidBodiesRejected() throws Exception {
        long listing = createPublishedListing(SELLER);
        for (String qty : new String[]{"-1", "0", "\"abc\"", "null"}) {
            mvc.perform(post("/api/listings/" + listing + "/reservations").with(asUser(BUYER1, "BUYER"))
                            .contentType(MediaType.APPLICATION_JSON).content("{\"quantityTon\": " + qty + "}"))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(post("/api/listings/" + listing + "/reservations").with(asUser(BUYER1, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{bozuk json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("TC-SEC-08: hata yanıtları iç ayrıntı (stack trace/SQL) sızdırmaz")
    void errorsDoNotLeakInternals() throws Exception {
        String body = mvc.perform(get("/api/reservations/999999").with(asUser(BUYER1, "BUYER")))
                .andReturn().getResponse().getContentAsString();
        assertThat(body).doesNotContain("Exception").doesNotContain("org.springframework").doesNotContain("SELECT ");
    }
}
