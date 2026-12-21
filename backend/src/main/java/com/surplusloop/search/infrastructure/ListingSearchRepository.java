package com.surplusloop.search.infrastructure;

import com.surplusloop.search.domain.ListingSearchRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ListingSearchRepository
        extends JpaRepository<ListingSearchRow, Long>, JpaSpecificationExecutor<ListingSearchRow> {
}
