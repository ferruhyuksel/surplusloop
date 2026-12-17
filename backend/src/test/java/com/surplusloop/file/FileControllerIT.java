package com.surplusloop.file;

import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.jdbc.Sql;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-FILE-07..10 */
@Sql("/sql/ferruh/users-fixture.sql")
class FileControllerIT extends AbstractIntegrationTest {

    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 13};
    static final byte[] PDF = "%PDF-1.7\ntest".getBytes();

    @Test
    void uploadImageThenAnyoneCanDownloadIt() throws Exception {
        String body = mvc.perform(multipart("/api/files")
                        .file(new MockMultipartFile("file", "demir.png", "image/png", PNG))
                        .with(asUser(101, "SELLER")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(body).get("id").asLong();

        mvc.perform(get("/api/files/" + id))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "image/png"))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(content().bytes(PNG));
    }

    @Test
    void documentRequiresLogin() throws Exception {
        String body = mvc.perform(multipart("/api/files")
                        .file(new MockMultipartFile("file", "sertifika.pdf", "application/pdf", PDF))
                        .with(asUser(101, "SELLER")))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(body).get("id").asLong();

        mvc.perform(get("/api/files/" + id)).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/files/" + id).with(asUser(102, "BUYER"))).andExpect(status().isOk());
    }

    @Test
    void anonymousUploadIs401AndBadFileIs400() throws Exception {
        mvc.perform(multipart("/api/files").file(new MockMultipartFile("file", "a.png", "image/png", PNG)))
                .andExpect(status().isUnauthorized());
        mvc.perform(multipart("/api/files")
                        .file(new MockMultipartFile("file", "a.exe", "application/octet-stream", new byte[]{'M', 'Z', 0, 0}))
                        .with(asUser(101, "SELLER")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_FILE_TYPE"));
    }

    @Test
    void unknownFileIs404() throws Exception {
        mvc.perform(get("/api/files/999999")).andExpect(status().isNotFound());
    }
}
