package com.surplusloop.listing.infrastructure;

import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.listing.domain.Listing;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListingRepository extends JpaRepository<Listing, Long> {

    @EntityGraph(attributePaths = {"photos", "documents"})
    Optional<Listing> findWithMediaById(Long id);

    List<Listing> findBySellerIdOrderByCreatedAtDesc(Long sellerId);

    List<Listing> findByLifecycleOrderByPublishedAtDesc(ListingLifecycle lifecycle, Pageable pageable);
}
