package com.surplusloop.search;

import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.search.application.SearchCriteriaMatcher;
import com.surplusloop.search.domain.ListingSearchCriteria;
import com.surplusloop.search.domain.ListingSearchRow;
import com.surplusloop.search.domain.ListingSearchSpecifications;
import com.surplusloop.search.infrastructure.ListingSearchRepository;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TC-SRC-24, TC-SRC-35..36 — "tek kaynak" iddiası: SQL (Specification) ve bellek (Matcher) aynı ölçüt için
 * aynı ilanları seçer; Türkçe harflerde (İ/I/ı/i) de.
 */
@Sql({"/sql/polat/search-fixture.sql", "/sql/polat/turkish-city-fixture.sql"})
class SearchRulesConsistencyIT extends AbstractIntegrationTest {

    private static final List<Long> ALL_IDS = List.of(301L, 302L, 303L, 304L, 305L, 306L, 307L, 308L, 309L, 310L, 311L);

    @Autowired ListingSearchRepository repository;
    @Autowired ListingQueryService listings;
    @Autowired StockService stock;
    @Autowired SearchCriteriaMatcher matcher;

    private static ListingSearchCriteria c(List<Integer> d, String grade, List<String> cond, String len, String city,
                                           String minTon, String maxPrice, Boolean cert) {
        return new ListingSearchCriteria(null, d, grade, cond, len, city, null,
                minTon == null ? null : new BigDecimal(minTon), maxPrice == null ? null : new BigDecimal(maxPrice), cert);
    }

    @Test
    void specificationAndMatcherAgree() {
        List<ListingSearchCriteria> cases = List.of(
                c(null, null, null, null, null, null, null, null),
                c(List.of(16), null, null, null, null, null, null, null),
                c(List.of(16, 12), "B500C", null, null, null, null, null, null),
                c(null, null, List.of("BENT_OR_CUT", "NEW_UNUSED"), null, null, null, null, null),
                c(null, null, null, "CUT_PIECES", null, null, null, null),
                c(null, "B500C", null, null, "İzmir", "5", null, null),
                c(null, null, null, null, null, "8", "21000", true),
                c(null, null, null, null, "Manisa", null, "19000", false),
                // TC-SRC-35: Türkçe harfler — iki taraf da aynı sonucu vermeli
                c(null, null, null, null, "AYDIN", null, null, null),
                c(null, null, null, null, "aydın", null, null, null),
                c(null, null, null, null, "izmir", null, null, null),
                c(null, null, null, null, "İZMİR", null, null, null));

        for (ListingSearchCriteria criteria : cases) {
            Set<Long> bySql = repository.findAll(ListingSearchSpecifications.from(criteria)).stream()
                    .map(ListingSearchRow::getId).collect(Collectors.toSet());
            Set<Long> byMemory = ALL_IDS.stream()
                    .filter(id -> matcher.matches(criteria, listings.getSummary(id), stock.get(id)))
                    .collect(Collectors.toSet());
            assertThat(byMemory).as("criteria=%s", criteria).isEqualTo(bySql);
        }
    }

    /** TC-SRC-36: "AYDIN" araması (büyük harf, Türkçe klavye) Aydın'daki ilanı döndürür. */
    @Test
    void uppercaseTurkishCityFindsListing() throws Exception {
        mvc.perform(get("/api/search/listings").param("city", "AYDIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].id").value(311));
    }
}
