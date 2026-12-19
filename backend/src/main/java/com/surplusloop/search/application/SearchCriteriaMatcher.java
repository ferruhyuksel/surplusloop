package com.surplusloop.search.application;

import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.search.domain.ListingSearchCriteria;
import org.springframework.stereotype.Component;

/**
 * Yeni yayınlanan bir ilanın kayıtlı aramaya uyup uymadığını bellekte değerlendirir.
 * Kural tek yerde ({@link ListingSearchCriteria#matches}) durur; SQL tarafındaki
 * {@code ListingSearchSpecifications} ile aynı sonucu vermesi {@code SearchRulesConsistencyIT} ile test edilir.
 */
@Component
public class SearchCriteriaMatcher {

    public boolean matches(ListingSearchCriteria criteria, ListingSummary listing, StockSnapshot stock) {
        return criteria.matches(listing, stock);
    }
}
