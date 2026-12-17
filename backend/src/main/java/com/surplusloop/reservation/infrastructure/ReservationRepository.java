package com.surplusloop.reservation.infrastructure;

import com.surplusloop.reservation.domain.Reservation;
import com.surplusloop.reservation.domain.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

/**
 * Rezervasyon repository'si.
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    boolean existsByListingIdAndBuyerIdAndStatusIn(Long listingId, Long buyerId, Collection<ReservationStatus> statuses);

    Page<Reservation> findByBuyerIdOrderByCreatedAtDesc(Long buyerId, Pageable pageable);

    Page<Reservation> findByBuyerIdAndStatusOrderByCreatedAtDesc(Long buyerId, ReservationStatus status, Pageable pageable);

    Page<Reservation> findBySellerIdOrderByCreatedAtDesc(Long sellerId, Pageable pageable);

    Page<Reservation> findBySellerIdAndStatusOrderByCreatedAtDesc(Long sellerId, ReservationStatus status, Pageable pageable);

    Page<Reservation> findBySellerIdAndListingIdOrderByCreatedAtDesc(Long sellerId, Long listingId, Pageable pageable);

    Page<Reservation> findBySellerIdAndStatusAndListingIdOrderByCreatedAtDesc(Long sellerId,
                                                                             ReservationStatus status,
                                                                             Long listingId,
                                                                             Pageable pageable);

    @Query("select r.listingId from Reservation r where r.id = :id")
    java.util.Optional<Long> findListingIdById(@Param("id") Long id);

    @Query("""
            select r.id from Reservation r
            where r.status in :statuses
              and r.expiresAt is not null
              and r.expiresAt <= :now
            order by r.expiresAt asc
            """)
    List<Long> findExpiredIds(@Param("statuses") Collection<ReservationStatus> statuses, @Param("now") Instant now);
}
