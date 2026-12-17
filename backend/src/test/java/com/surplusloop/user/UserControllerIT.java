package com.surplusloop.user;

import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-USR-05..07 */
@Sql("/sql/ferruh/users-fixture.sql")
class UserControllerIT extends AbstractIntegrationTest {

    @Test
    void updateProfileAndCompany() throws Exception {
        mvc.perform(put("/api/users/me").with(asUser(101, "SELLER")).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Yeni Ad","company":{"name":"Yeni Şirket","city":"Bursa","phone":"02240000000","companyType":"SUPPLIER"}}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Yeni Ad"))
                .andExpect(jsonPath("$.company.city").value("Bursa"))
                .andExpect(jsonPath("$.company.taxNumber").value("1000000101"));

        mvc.perform(get("/api/users/me").with(asUser(101, "SELLER")))
                .andExpect(jsonPath("$.companyName").value("Yeni Şirket"));
    }

    @Test
    void wrongCurrentPasswordIs400() throws Exception {
        mvc.perform(put("/api/users/me/password").with(asUser(101, "SELLER")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"Yanlis123\",\"newPassword\":\"YeniSifre99\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("WRONG_CURRENT_PASSWORD"));
    }

    @Test
    void weakNewPasswordIs400() throws Exception {
        mvc.perform(put("/api/users/me/password").with(asUser(101, "SELLER")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"Demo1234\",\"newPassword\":\"kisa\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("WEAK_PASSWORD"));
    }
}
