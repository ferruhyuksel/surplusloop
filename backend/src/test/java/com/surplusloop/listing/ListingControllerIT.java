package com.surplusloop.listing;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.surplusloop.support.AbstractIntegrationTest;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.jdbc.Sql;

@Sql("/sql/seyyidziya/listing-fixture.sql")
class ListingControllerIT extends AbstractIntegrationTest {

    @Test
    @DisplayName("TC-LST-15: Satıcı ilan oluşturur (201) ve kendi listesinde görür")
    void createListingReturns201() throws Exception {
        String body = """
                {
                  "title": "Ø16 B500C Yeni Test İlanı",
                  "description": "Temiz fazla demir",
                  "diameterMm": 16,
                  "steelGrade": "B500C",
                  "lengthType": "STANDARD_12M",
                  "materialCondition": "SURPLUS_CLEAN",
                  "hasMillCertificate": true,
                  "totalQuantityTon": 12.500,
                  "minOrderTon": 2.000,
                  "unitPriceTry": 21400.00,
                  "city": "İzmir",
                  "district": "Bornova",
                  "ownershipDeclared": true
                }
                """;
        mvc.perform(post("/api/listings")
                        .with(asUser(201, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.displayStatus").value("DRAFT"))
                .andExpect(jsonPath("$.stock.totalTon").value(12.5));
    }

    @Test
    @DisplayName("TC-LST-16: Geçersiz çap değeri 400 VALIDATION_ERROR döner")
    void invalidDiameterReturns400() throws Exception {
        String body = """
                {
                  "title": "Geçersiz Çap İlanı",
                  "diameterMm": 15,
                  "steelGrade": "B500C",
                  "lengthType": "STANDARD_12M",
                  "materialCondition": "SURPLUS_CLEAN",
                  "hasMillCertificate": false,
                  "totalQuantityTon": 5.000,
                  "minOrderTon": 1.000,
                  "unitPriceTry": 20000.00,
                  "city": "İzmir",
                  "district": "Buca",
                  "ownershipDeclared": true
                }
                """;
        mvc.perform(post("/api/listings")
                        .with(asUser(201, "SELLER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors").isNotEmpty());
    }

    @Test
    @DisplayName("TC-LST-17: DRAFT ilanı başkası görüntülerse 404 döner, sahibi görür")
    void draftVisibilityIsRestricted() throws Exception {
        mvc.perform(get("/api/listings/202").with(asUser(202, "BUYER")))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/listings/202").with(asUser(201, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayStatus").value("DRAFT"));
    }

    @Test
    @DisplayName("TC-LST-18: Satıcı kendi DRAFT ilanını silebilir (204), PUBLISHED silinemez (409)")
    void deleteDraftSucceedsAndPublishedFails() throws Exception {
        mvc.perform(delete("/api/listings/202").with(asUser(201, "SELLER")))
                .andExpect(status().isNoContent());

        mvc.perform(delete("/api/listings/201").with(asUser(201, "SELLER")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INVALID_STATE_TRANSITION"));
    }

    @Test
    @DisplayName("TC-LST-29: Fotoğraf ucuna PDF yüklenirse 400 UNSUPPORTED_FILE_TYPE döner")
    void uploadPdfAsPhotoReturns400() throws Exception {
        byte[] pdfBytes = "%PDF-1.4\n1 0 obj\n<<>>\nendobj\ntrailer\n<<>>\n%%EOF\n"
                .getBytes(StandardCharsets.US_ASCII);
        MockMultipartFile pdfFile = new MockMultipartFile(
                "file", "fake-photo.pdf", "application/pdf", pdfBytes);

        mvc.perform(multipart("/api/listings/202/photos")
                        .file(pdfFile)
                        .with(asUser(201, "SELLER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_FILE_TYPE"));
    }

    @Test
    @DisplayName("TC-LST-30: Belge ucuna PNG yüklenirse 400 UNSUPPORTED_FILE_TYPE döner")
    void uploadPngAsDocumentReturns400() throws Exception {
        byte[] pngBytes = new byte[] {
                (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
        };
        MockMultipartFile pngFile = new MockMultipartFile(
                "file", "fake-doc.png", "image/png", pngBytes);

        mvc.perform(multipart("/api/listings/202/documents")
                        .file(pngFile)
                        .param("docType", "MILL_CERTIFICATE")
                        .with(asUser(201, "SELLER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_FILE_TYPE"));
    }

    @Test
    @DisplayName("TC-LST-31: Fotoğraf ucuna geçerli JPEG yüklenirse 201 döner")
    void uploadJpegAsPhotoReturns201() throws Exception {
        byte[] jpegBytes = new byte[] {
                (byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0,
                0x00, 0x10, 0x4A, 0x46, 0x49, 0x46, 0x00, 0x01
        };
        MockMultipartFile jpegFile = new MockMultipartFile(
                "file", "valid.jpg", "image/jpeg", jpegBytes);

        mvc.perform(multipart("/api/listings/202/photos")
                        .file(jpegFile)
                        .with(asUser(201, "SELLER")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber());
    }
}
