package com.surplusloop.stock.infrastructure;

import com.surplusloop.stock.domain.ListingStock;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Stok repository'si: satır bazlı karamsar kilitleme ({@code SELECT ... FOR UPDATE}).
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
public interface ListingStockRepository extends JpaRepository<ListingStock, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000"))
    @Query("select s from ListingStock s where s.listingId = :listingId")
    Optional<ListingStock> findByListingIdForUpdate(@Param("listingId") Long listingId);
}
