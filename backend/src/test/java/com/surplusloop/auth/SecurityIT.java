package com.surplusloop.auth;

import com.surplusloop.auth.infrastructure.JwtService;
import com.surplusloop.contracts.user.Role;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-AUTH-15..19 — güvenlik zinciri ve standart hata formatı. */
@Sql("/sql/ferruh/users-fixture.sql")
class SecurityIT extends AbstractIntegrationTest {

    @Autowired JwtService jwtService;

    @Test
    void noTokenIs401() throws Exception {
        mvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void invalidTokenIs401() throws Exception {
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer bozuk.token.degeri"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void buyerCannotUseAdminEndpoint() throws Exception {
        mvc.perform(get("/api/admin/users").with(asUser(102, "BUYER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void tokenOfSuspendedUserIsRejectedImmediately() throws Exception {
        String token = jwtService.generate(103L, List.of(Role.BUYER)); // askıya alınmadan önce alınmış gibi
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void malformedJsonIs400ApiError() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content("{\"email\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"))
                .andExpect(jsonPath("$.path").value("/api/auth/login"));
    }
}
