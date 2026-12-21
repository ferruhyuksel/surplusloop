package com.surplusloop.notification;

import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-NTF-13..17 — bildirim uçları: liste, okunmamış sayısı, okundu işaretleme, sahiplik. */
@Sql("/sql/polat/search-fixture.sql")
class NotificationControllerIT extends AbstractIntegrationTest {

    @BeforeEach
    void notifications() {
        jdbc.update("""
            INSERT INTO notifications (id, recipient_id, type, title, message, link, ref_key, is_read) VALUES
              (301, 303, 'RESERVATION_ACCEPTED', 'A', 'a', '/my/reservations', 'k1', FALSE),
              (302, 303, 'TRANSACTION_COMPLETED', 'B', 'b', '/agreements/1',  'k2', FALSE),
              (303, 303, 'DELIVERY_RECORDED',     'C', 'c', '/agreements/1',  'k3', TRUE),
              (304, 304, 'RESERVATION_CREATED',   'D', 'd', '/my/incoming-reservations', 'k4', FALSE)""");
    }

    @Test
    void listsOnlyOwnNotifications() throws Exception {
        mvc.perform(get("/api/notifications").with(asUser(303, "BUYER")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(3));
        mvc.perform(get("/api/notifications").param("unreadOnly", "true").with(asUser(303, "BUYER")))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void unreadCountReflectsState() throws Exception {
        mvc.perform(get("/api/notifications/unread-count").with(asUser(303, "BUYER")))
                .andExpect(jsonPath("$.count").value(2));
        mvc.perform(get("/api/notifications/unread-count").with(asUser(304, "BUYER")))
                .andExpect(jsonPath("$.count").value(1));
    }

    @Test
    void markReadWorksForOwnerAndIsForbiddenForOthers() throws Exception {
        mvc.perform(patch("/api/notifications/304/read").with(asUser(303, "BUYER"))).andExpect(status().isForbidden());
        mvc.perform(patch("/api/notifications/301/read").with(asUser(303, "BUYER")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.read").value(true));
        mvc.perform(get("/api/notifications/unread-count").with(asUser(303, "BUYER")))
                .andExpect(jsonPath("$.count").value(1));
        mvc.perform(patch("/api/notifications/999999/read").with(asUser(303, "BUYER"))).andExpect(status().isNotFound());
    }

    @Test
    void readAllOnlyAffectsCaller() throws Exception {
        mvc.perform(patch("/api/notifications/read-all").with(asUser(303, "BUYER")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.updated").value(2));
        mvc.perform(get("/api/notifications/unread-count").with(asUser(303, "BUYER"))).andExpect(jsonPath("$.count").value(0));
        mvc.perform(get("/api/notifications/unread-count").with(asUser(304, "BUYER"))).andExpect(jsonPath("$.count").value(1));
    }

    @Test
    void requiresLogin_andValidatesPaging() throws Exception {
        mvc.perform(get("/api/notifications")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/notifications").param("size", "500").with(asUser(303, "BUYER"))).andExpect(status().isBadRequest());
    }
}
