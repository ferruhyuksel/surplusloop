package com.surplusloop.search;

import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-SRC-25..30 — kayıtlı arama CRUD, sahiplik, limit ve doğrulama. */
@Sql("/sql/polat/search-fixture.sql")
class SavedSearchControllerIT extends AbstractIntegrationTest {

    private static final String URL = "/api/saved-searches";

    private String body(Map<String, Object> m) throws Exception {
        return json.writeValueAsString(m);
    }

    private long create(long buyer, Map<String, Object> m) throws Exception {
        MvcResult r = mvc.perform(post(URL).with(asUser(buyer, "BUYER")).contentType(MediaType.APPLICATION_JSON).content(body(m)))
                .andExpect(status().isCreated()).andReturn();
        return json.readTree(r.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    void buyerCanCreateAndListOwnSavedSearch() throws Exception {
        mvc.perform(post(URL).with(asUser(303, "BUYER")).contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("name", "Ø16", "diameterMm", 16, "steelGrade", "b500c", "city", "İzmir", "minQuantityTon", 5))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.steelGrade").value("B500C"))
                .andExpect(jsonPath("$.active").value(true));
        mvc.perform(get(URL).with(asUser(303, "BUYER")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get(URL).with(asUser(304, "BUYER")))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void searchWithoutAnyCriterionIsRejected() throws Exception {
        mvc.perform(post(URL).with(asUser(303, "BUYER")).contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("name", "Boş"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidValuesAreRejected() throws Exception {
        mvc.perform(post(URL).with(asUser(303, "BUYER")).contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("name", "x", "diameterMm", 99))))
                .andExpect(status().isBadRequest());
        mvc.perform(post(URL).with(asUser(303, "BUYER")).contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("name", "", "diameterMm", 16))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void eleventhSavedSearchIsConflict() throws Exception {
        for (int i = 0; i < 10; i++) create(303, Map.of("name", "S" + i, "diameterMm", 16));
        mvc.perform(post(URL).with(asUser(303, "BUYER")).contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("name", "11", "diameterMm", 16))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SAVED_SEARCH_LIMIT"));
    }

    @Test
    void othersCannotChangeOrDelete_ownerCan() throws Exception {
        long id = create(303, Map.of("name", "Benim", "diameterMm", 16));
        mvc.perform(patch(URL + "/" + id).with(asUser(304, "BUYER")).contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("active", false))))
                .andExpect(status().isForbidden());
        mvc.perform(delete(URL + "/" + id).with(asUser(304, "BUYER"))).andExpect(status().isForbidden());

        mvc.perform(patch(URL + "/" + id).with(asUser(303, "BUYER")).contentType(MediaType.APPLICATION_JSON)
                        .content(body(Map.of("active", false, "name", "Yeni ad"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.name").value("Yeni ad"));
        mvc.perform(delete(URL + "/" + id).with(asUser(303, "BUYER"))).andExpect(status().isNoContent());
        mvc.perform(delete(URL + "/" + id).with(asUser(303, "BUYER"))).andExpect(status().isNotFound());
    }

    @Test
    void onlyBuyersAndLoggedInUsersAllowed() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
        mvc.perform(get(URL).with(asUser(302, "SELLER"))).andExpect(status().isForbidden());
    }
}
