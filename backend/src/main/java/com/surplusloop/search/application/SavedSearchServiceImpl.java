package com.surplusloop.search.application;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.search.api.dto.SavedSearchPatchRequest;
import com.surplusloop.search.api.dto.SavedSearchRequest;
import com.surplusloop.search.api.dto.SavedSearchResponse;
import com.surplusloop.search.domain.SavedSearch;
import com.surplusloop.search.infrastructure.SavedSearchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class SavedSearchServiceImpl implements SavedSearchService {

    static final int MAX_PER_USER = 10;

    private final SavedSearchRepository repository;
    private final CurrentUserProvider currentUser;

    @Override
    @Transactional
    public SavedSearchResponse create(SavedSearchRequest r) {
        Long userId = currentUser.currentUserId();
        SavedSearch s = new SavedSearch();
        s.setBuyerId(userId);
        s.setName(r.name().trim());
        s.setDiameterMm(r.diameterMm());
        s.setSteelGrade(upper(r.steelGrade()));
        s.setMaterialCondition(upper(r.materialCondition()));
        s.setLengthType(upper(r.lengthType()));
        s.setCity(blankToNull(r.city()));
        s.setMinQuantityTon(r.minQuantityTon());
        s.setMaxUnitPriceTry(r.maxUnitPriceTry());
        s.setHasMillCertificate(r.hasMillCertificate());

        if (!s.toCriteria().hasAnyFilter())
            throw new ValidationException("Kayıtlı arama için en az bir ölçüt girilmeli");
        ListingSearchServiceImpl.validateFilters(s.toCriteria());
        if (repository.countByBuyerId(userId) >= MAX_PER_USER)
            throw new ConflictException("SAVED_SEARCH_LIMIT", "En fazla " + MAX_PER_USER + " kayıtlı arama oluşturulabilir");
        return SavedSearchResponse.from(repository.save(s));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SavedSearchResponse> listMine() {
        return repository.findByBuyerIdOrderByCreatedAtDesc(currentUser.currentUserId())
                .stream().map(SavedSearchResponse::from).toList();
    }

    @Override
    @Transactional
    public SavedSearchResponse patch(Long id, SavedSearchPatchRequest r) {
        SavedSearch s = owned(id);
        if (r.name() != null) {
            if (r.name().isBlank()) throw new ValidationException("Ad boş olamaz");
            s.setName(r.name().trim());
        }
        if (r.active() != null) s.setActive(r.active());
        return SavedSearchResponse.from(repository.save(s));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        repository.delete(owned(id));
    }

    private SavedSearch owned(Long id) {
        SavedSearch s = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Saved search " + id + " not found"));
        if (!s.getBuyerId().equals(currentUser.currentUserId()))
            throw new ForbiddenException("Bu kayıtlı arama size ait değil");
        return s;
    }

    private static String upper(String v) {
        return v == null || v.isBlank() ? null : v.trim().toUpperCase(Locale.ROOT);
    }

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }
}
