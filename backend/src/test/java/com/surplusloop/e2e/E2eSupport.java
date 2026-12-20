package com.surplusloop.e2e;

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
}
