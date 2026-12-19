package com.surplusloop.search.application;

import com.surplusloop.common.PageResponse;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.search.api.dto.SearchListingResponse;
import com.surplusloop.search.domain.ListingSearchCriteria;
import com.surplusloop.search.domain.ListingSearchRow;
import com.surplusloop.search.domain.ListingSearchSpecifications;
import com.surplusloop.search.infrastructure.ListingSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ListingSearchServiceImpl implements ListingSearchService {

    static final int MAX_PAGE_SIZE = 50;
    static final Set<Integer> DIAMETERS = Set.of(8, 10, 12, 14, 16, 18, 20, 22, 25, 28, 32);
    static final Set<String> GRADES = Set.of("B420C", "B500C");
    static final Set<String> LENGTH_TYPES = Set.of("STANDARD_12M", "CUT_PIECES");
    static final Set<String> CONDITIONS = Set.of("NEW_UNUSED", "SURPLUS_CLEAN", "LIGHT_SURFACE_RUST", "BENT_OR_CUT");

    private final ListingSearchRepository repository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<SearchListingResponse> search(ListingSearchCriteria criteria, String sort, int page, int size) {
        validate(criteria, page, size);
        PageRequest pageable = PageRequest.of(page, size, toSort(sort));
        return PageResponse.from(
                repository.findAll(ListingSearchSpecifications.from(criteria), pageable),
                SearchListingResponse::from);
    }

    /** Ölçüt doğrulaması — kayıtlı arama servisi de aynı kuralı kullanır. */
    static void validate(ListingSearchCriteria c, int page, int size) {
        if (page < 0) throw new ValidationException("page negatif olamaz");
        if (size < 1 || size > MAX_PAGE_SIZE) throw new ValidationException("size 1 ile " + MAX_PAGE_SIZE + " arasında olmalı");
        validateFilters(c);
    }

    static void validateFilters(ListingSearchCriteria c) {
        if (c.diameterMm() != null && c.diameterMm().stream().anyMatch(d -> !DIAMETERS.contains(d)))
            throw new ValidationException("Geçersiz çap. İzin verilenler: " + DIAMETERS);
        if (c.steelGrade() != null && !GRADES.contains(c.steelGrade().toUpperCase(Locale.ROOT)))
            throw new ValidationException("Geçersiz çelik sınıfı (B420C veya B500C)");
        if (c.lengthType() != null && !LENGTH_TYPES.contains(c.lengthType().toUpperCase(Locale.ROOT)))
            throw new ValidationException("Geçersiz boy tipi");
        if (c.condition() != null && c.condition().stream().anyMatch(v -> !CONDITIONS.contains(v.toUpperCase(Locale.ROOT))))
            throw new ValidationException("Geçersiz malzeme durumu");
        if (c.maxUnitPrice() != null && c.maxUnitPrice().compareTo(BigDecimal.ZERO) <= 0)
            throw new ValidationException("maxUnitPrice pozitif olmalı");
        if (c.minAvailableTon() != null && c.minAvailableTon().compareTo(BigDecimal.ZERO) < 0)
            throw new ValidationException("minAvailableTon negatif olamaz");
        if (c.q() != null && c.q().length() > 100)
            throw new ValidationException("Arama metni en fazla 100 karakter olabilir");
    }

    private static Sort toSort(String sort) {
        String key = sort == null || sort.isBlank() ? "newest" : sort;
        Sort byId = Sort.by(Sort.Direction.DESC, "id");
        return switch (key) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "unitPriceTry").and(byId);
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "unitPriceTry").and(byId);
            case "newest" -> Sort.by(Sort.Direction.DESC, "publishedAt").and(byId);
            case "quantity_desc" -> Sort.by(Sort.Direction.DESC, "availableTon").and(byId);
            default -> throw new ValidationException("Geçersiz sort: " + key);
        };
    }
}
