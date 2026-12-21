package com.surplusloop.search.infrastructure;

import com.surplusloop.search.domain.SavedSearch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavedSearchRepository extends JpaRepository<SavedSearch, Long> {
    List<SavedSearch> findByBuyerIdOrderByCreatedAtDesc(Long buyerId);
    long countByBuyerId(Long buyerId);
    List<SavedSearch> findByActiveTrue();
}
