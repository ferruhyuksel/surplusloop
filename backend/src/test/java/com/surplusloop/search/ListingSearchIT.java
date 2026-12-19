package com.surplusloop.search;

import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.jdbc.Sql;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TC-SRC-13..23 — arama ucu. Fixture: sql/polat/search-fixture.sql (aranabilir: 301,302,303,304,309,310).
 */
@Sql("/sql/polat/search-fixture.sql")
class ListingSearchIT extends AbstractIntegrationTest {

    private static final String URL = "/api/search/listings";

    @Test
    void onlyPublishedListingsWithAvailableStockAreReturned_noLoginNeeded() throws Exception {
        mvc.perform(get(URL).param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(6))
                .andExpect(jsonPath("$.content[*].id").value(containsInAnyOrder(301, 302, 303, 304, 309, 310)))
                .andExpect(jsonPath("$.content[0].displayStatus").value("AVAILABLE"));
    }

    @Test
    void multipleDiametersAreCombinedWithOr() throws Exception {
        mvc.perform(get(URL).param("diameterMm", "16").param("diameterMm", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].id").value(containsInAnyOrder(301, 302, 304, 310)));
    }

    @Test
    void gradeAndCityFiltersAreCombinedWithAnd() throws Exception {
        mvc.perform(get(URL).param("steelGrade", "B500C").param("city", "İzmir"))
                .andExpect(jsonPath("$.content[*].id").value(containsInAnyOrder(301, 309, 310)));
    }

    @Test
    void priceAvailabilityAndCertificateFilters() throws Exception {
        mvc.perform(get(URL).param("maxUnitPrice", "20000"))
                .andExpect(jsonPath("$.content[*].id").value(containsInAnyOrder(302, 303, 309)));
        mvc.perform(get(URL).param("minAvailableTon", "8"))
                .andExpect(jsonPath("$.content[*].id").value(containsInAnyOrder(301, 303, 309)));
        mvc.perform(get(URL).param("hasMillCertificate", "true"))
                .andExpect(jsonPath("$.content[*].id").value(containsInAnyOrder(301, 302, 309, 310)));
    }

    @Test
    void conditionAndLengthTypeFilters() throws Exception {
        mvc.perform(get(URL).param("condition", "BENT_OR_CUT"))
                .andExpect(jsonPath("$.content[*].id").value(containsInAnyOrder(304)));
        mvc.perform(get(URL).param("lengthType", "CUT_PIECES"))
                .andExpect(jsonPath("$.content[*].id").value(containsInAnyOrder(304)));
    }

    @Test
    void textSearchMatchesTitleCaseInsensitively() throws Exception {
        mvc.perform(get(URL).param("q", "bornova"))
                .andExpect(jsonPath("$.content[*].id").value(containsInAnyOrder(301, 310)));
    }

    @Test
    void sortingModes() throws Exception {
        mvc.perform(get(URL).param("sort", "price_asc")).andExpect(jsonPath("$.content[0].id").value(303));
        mvc.perform(get(URL).param("sort", "price_desc")).andExpect(jsonPath("$.content[0].id").value(310));
        mvc.perform(get(URL).param("sort", "quantity_desc")).andExpect(jsonPath("$.content[0].id").value(303));
        mvc.perform(get(URL).param("sort", "newest")).andExpect(jsonPath("$.content[0].id").value(310));
    }

    @Test
    void paginationWorks() throws Exception {
        mvc.perform(get(URL).param("size", "4").param("page", "1"))
                .andExpect(jsonPath("$.totalElements").value(6))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(2));
    }

    @Test
    void coverPhotoUrlIsExposed() throws Exception {
        mvc.perform(get(URL).param("q", "Bornova fazlası"))
                .andExpect(jsonPath("$.content[0].id").value(301))
                .andExpect(jsonPath("$.content[0].coverPhotoUrl").value("/api/files/351"));
    }

    @Test
    void invalidParametersReturn400() throws Exception {
        mvc.perform(get(URL).param("diameterMm", "99")).andExpect(status().isBadRequest());
        mvc.perform(get(URL).param("maxUnitPrice", "-5")).andExpect(status().isBadRequest());
        mvc.perform(get(URL).param("steelGrade", "X1")).andExpect(status().isBadRequest());
        mvc.perform(get(URL).param("size", "51")).andExpect(status().isBadRequest());
        mvc.perform(get(URL).param("sort", "bogus")).andExpect(status().isBadRequest());
    }

    @Test
    void sqlInjectionAttemptIsTreatedAsPlainText() throws Exception {
        mvc.perform(get(URL).param("q", "' OR 1=1--"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
        mvc.perform(get(URL).param("city", "x' OR '1'='1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0));
    }
}
