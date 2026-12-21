package com.surplusloop.e2e;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.surplusloop.support.AbstractIntegrationTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;

/** E2E testleri için ortak yardımcılar: ilan oluştur/yayınla, rezerve et (hepsi gerçek API üzerinden). */
abstract class E2eSupport extends AbstractIntegrationTest {

    static final long SELLER = 681, BUYER1 = 682, BUYER2 = 683, ADMIN = 684, SELLER2 = 685;

    /** Ø16 B500C, 10 ton, min 2 ton ilanı oluşturur ve yayınlar; id döner. */
    protected long createPublishedListing(long sellerId) throws Exception {
        String res = mvc.perform(post("/api/listings").with(asUser(sellerId, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Ø16 B500C E2E","description":"E2E ilan","diameterMm":16,"steelGrade":"B500C",
                                 "lengthType":"STANDARD_12M","materialCondition":"SURPLUS_CLEAN","hasMillCertificate":true,
                                 "totalQuantityTon":10.000,"minOrderTon":2.000,"unitPriceTry":21500.00,
                                 "city":"İzmir","district":"Bornova","ownershipDeclared":true}"""))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long id = json.readTree(res).get("id").asLong();
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10, 0x4A, 0x46, 0x49, 0x46, 0x00, 0x01};
        mvc.perform(multipart("/api/listings/" + id + "/photos")
                        .file(new MockMultipartFile("file", "demir.jpg", "image/jpeg", jpeg))
                        .with(asUser(sellerId, "SELLER")))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/listings/" + id + "/publish").with(asUser(sellerId, "SELLER")))
                .andExpect(status().isOk());
        return id;
    }

    protected long reserve(long listingId, long buyerId, String ton) throws Exception {
        String res = mvc.perform(post("/api/listings/" + listingId + "/reservations").with(asUser(buyerId, "BUYER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"quantityTon\": " + ton + "}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("id").asLong();
    }

    /** Rezerve eder ve satıcı olarak kabul eder; rezervasyon id döner. */
    protected long reserveAndAccept(long listingId, long buyerId, long sellerId, String ton) throws Exception {
        long r = reserve(listingId, buyerId, ton);
        mvc.perform(post("/api/reservations/" + r + "/accept").with(asUser(sellerId, "SELLER")))
                .andExpect(status().isOk());
        return r;
    }

    /** Kabul edilmiş rezervasyondan anlaşma önerir (ton başı 21.000 ₺, satıcı teslim eder); anlaşma id döner. */
    protected long propose(long reservationId, long sellerId) throws Exception {
        String res = mvc.perform(post("/api/reservations/" + reservationId + "/agreement")
                        .with(asUser(sellerId, "SELLER")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"unitPriceTry":21000.00,"deliveryMethod":"SELLER_DELIVERS",
                                 "deliveryAddress":"Bornova Şantiyesi, İzmir",
                                 "plannedDeliveryDate":"%s","terms":"E2E teslim"}""".formatted(java.time.LocalDate.now().plusDays(3))))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("id").asLong();
    }

    protected void confirm(long agreementId, long buyerId) throws Exception {
        mvc.perform(post("/api/agreements/" + agreementId + "/confirm").with(asUser(buyerId, "BUYER")))
                .andExpect(status().isOk());
    }

    /** Teslimat planlar, irsaliye (JPEG) yükler ve teslim kaydı girer. */
    protected void scheduleAndDeliver(long agreementId, long sellerId, String ton) throws Exception {
        mvc.perform(post("/api/agreements/" + agreementId + "/schedule-delivery").with(asUser(sellerId, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"scheduledDate":"%s","carrierName":"Ege Nakliyat","vehiclePlate":"35 ABC 123"}"""
                                .formatted(java.time.LocalDate.now().plusDays(2))))
                .andExpect(status().isOk());
        byte[] jpeg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10, 0x4A, 0x46, 0x49, 0x46, 0x00, 0x01};
        String file = mvc.perform(multipart("/api/files")
                        .file(new MockMultipartFile("file", "irsaliye.jpg", "image/jpeg", jpeg))
                        .with(asUser(sellerId, "SELLER")))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        long proofId = json.readTree(file).get("id").asLong();
        mvc.perform(post("/api/agreements/" + agreementId + "/deliver").with(asUser(sellerId, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"deliveredQuantityTon\":" + ton + ",\"receiverName\":\"Ayşe Kaya\",\"proofFileId\":"
                                + proofId + ",\"notes\":\"Eksiksiz teslim\"}"))
                .andExpect(status().isOk());
    }

    /** Asenkron dinleyiciler (AFTER_COMMIT + @Async) için en fazla ~5 sn bekleyerek bildirim tipini arar. */
    protected boolean awaitNotification(long userId, String role, String type) throws Exception {
        for (int i = 0; i < 50; i++) {
            String res = mvc.perform(get("/api/notifications").with(asUser(userId, role)))
                    .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            for (var n : json.readTree(res).get("content")) {
                if (type.equals(n.get("type").asText())) return true;
            }
            Thread.sleep(100);
        }
        return false;
    }
}
