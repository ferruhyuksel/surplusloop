package com.surplusloop.listing.infrastructure;

import com.surplusloop.listing.domain.ListingPhoto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListingPhotoRepository extends JpaRepository<ListingPhoto, Long> {
}
