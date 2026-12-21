package com.surplusloop.search.application;

import com.surplusloop.common.PageResponse;
import com.surplusloop.search.api.dto.SearchListingResponse;
import com.surplusloop.search.domain.ListingSearchCriteria;

public interface ListingSearchService {
    PageResponse<SearchListingResponse> search(ListingSearchCriteria criteria, String sort, int page, int size);
}
