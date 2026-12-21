package com.surplusloop.search.application;

import com.surplusloop.search.api.dto.SavedSearchPatchRequest;
import com.surplusloop.search.api.dto.SavedSearchRequest;
import com.surplusloop.search.api.dto.SavedSearchResponse;

import java.util.List;

public interface SavedSearchService {
    SavedSearchResponse create(SavedSearchRequest request);
    List<SavedSearchResponse> listMine();
    SavedSearchResponse patch(Long id, SavedSearchPatchRequest request);
    void delete(Long id);
}
