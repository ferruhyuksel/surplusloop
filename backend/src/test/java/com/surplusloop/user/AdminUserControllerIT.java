package com.surplusloop.user;

import com.surplusloop.contracts.events.UserSuspendedEvent;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-USR-01..04 */
@Sql("/sql/ferruh/users-fixture.sql")
@RecordApplicationEvents
class AdminUserControllerIT extends AbstractIntegrationTest {

    @Autowired ApplicationEvents events;

    @Test
    void adminSearchesUsers() throws Exception {
        // şirket adında, büyük/küçük harf duyarsız → Test Demir'deki 2 kullanıcı
        mvc.perform(get("/api/admin/users").param("q", "test demir").with(asUser(100, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
        mvc.perform(get("/api/admin/users").param("q", "eşleşmeyen").with(asUser(100, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(get("/api/admin/users").param("q", "buyer102").with(asUser(100, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].companyName").value("Test Demir"));
        mvc.perform(get("/api/admin/users").with(asUser(100, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(4));
    }

    @Test
    void suspendUserPublishesEventAndBlocksLogin() throws Exception {
        mvc.perform(patch("/api/admin/users/102/status").with(asUser(100, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SUSPENDED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUSPENDED"));

        assertThat(events.stream(UserSuspendedEvent.class)).containsExactly(new UserSuspendedEvent(102L));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"buyer102@test.local\",\"password\":\"Demo1234\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCannotSuspendSelf() throws Exception {
        mvc.perform(patch("/api/admin/users/100/status").with(asUser(100, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SUSPENDED\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CANNOT_CHANGE_OWN_STATUS"));
    }

    @Test
    void unknownUserIs404AndInvalidStatusIs400() throws Exception {
        mvc.perform(patch("/api/admin/users/199/status").with(asUser(100, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"SUSPENDED\"}"))
                .andExpect(status().isNotFound());
        mvc.perform(patch("/api/admin/users/102/status").with(asUser(100, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"DELETED\"}"))
                .andExpect(status().isBadRequest());
    }

    private static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder post(String url) {
        return org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(url);
    }
}
