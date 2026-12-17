package com.surplusloop.auth;

import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-AUTH-10..14 — register → login → /me uçtan uca (gerçek JWT). */
@Sql("/sql/ferruh/users-fixture.sql")
class AuthControllerIT extends AbstractIntegrationTest {

    private static final String REGISTER_BODY = """
            {"email":"yeni@firma.com","password":"Gizli123","fullName":"Yeni Kullanıcı",
             "roles":["BUYER","SELLER"],
             "company":{"name":"Yeni Yapı","taxNumber":"9876543210","city":"Aydın","phone":"02560000000","companyType":"CONTRACTOR"}}
            """;

    @Test
    void registerThenLoginThenMe() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(REGISTER_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.roles", hasItem("SELLER")));

        String token = login("yeni@firma.com", "Gizli123");

        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("yeni@firma.com"))
                .andExpect(jsonPath("$.companyName").value("Yeni Yapı"))
                .andExpect(jsonPath("$.company.taxNumber").value("9876543210"));
    }

    @Test
    void registerValidationErrorsReturnFieldErrors() throws Exception {
        String bad = """
                {"email":"not-an-email","password":"x","fullName":"","roles":[],
                 "company":{"name":"A","taxNumber":"123","city":"B","phone":"05320000000","companyType":"CONTRACTOR"}}
                """;
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("email")))
                .andExpect(jsonPath("$.fieldErrors[*].field", hasItem("company.taxNumber")));
    }

    @Test
    void duplicateEmailIs409() throws Exception {
        String dup = REGISTER_BODY.replace("yeni@firma.com", "buyer102@test.local");
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(dup))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_ALREADY_USED"));
    }

    @Test
    void wrongPasswordIs401AndSuspendedUserIs403() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", "buyer102@test.local", "password", "Yanlis123"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", "banned103@test.local", "password", "Demo1234"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ACCOUNT_SUSPENDED"));
    }

    @Test
    void changePasswordThenLoginWithNewPassword() throws Exception {
        String token = login("seller101@test.local", "Demo1234");

        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/users/me/password")
                        .header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"Demo1234\",\"newPassword\":\"YeniSifre99\"}"))
                .andExpect(status().isNoContent());

        login("seller101@test.local", "YeniSifre99");
    }

    private String login(String email, String password) throws Exception {
        MvcResult res = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return json.readTree(res.getResponse().getContentAsString()).get("token").asText();
    }
}
