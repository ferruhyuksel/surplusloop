package com.surplusloop.search.api;

import com.surplusloop.common.PageResponse;
import com.surplusloop.search.api.dto.SearchListingResponse;
import com.surplusloop.search.application.ListingSearchService;
import com.surplusloop.search.domain.ListingSearchCriteria;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/** Arama ucu (Bölüm 8.4). Herkese açık; yalnızca müsait ilanlar döner. */
@Tag(name = "Search", description = "İlan arama ve filtreleme")
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class ListingSearchController {

    private final ListingSearchService searchService;

    @Operation(summary = "Müsait ilanları filtreler ve sıralar")
    @GetMapping("/listings")
    public PageResponse<SearchListingResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) List<Integer> diameterMm,
            @RequestParam(required = false) String steelGrade,
            @RequestParam(required = false) List<String> condition,
            @RequestParam(required = false) String lengthType,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) BigDecimal minAvailableTon,
            @RequestParam(required = false) BigDecimal maxUnitPrice,
            @RequestParam(required = false) Boolean hasMillCertificate,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        ListingSearchCriteria criteria = new ListingSearchCriteria(
                blankToNull(q), diameterMm, blankToNull(steelGrade), condition, blankToNull(lengthType),
                blankToNull(city), blankToNull(district), minAvailableTon, maxUnitPrice, hasMillCertificate);
        return searchService.search(criteria, sort, page, size);
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
