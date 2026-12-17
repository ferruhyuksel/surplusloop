package com.surplusloop.listing.infrastructure;

import com.surplusloop.listing.domain.ListingDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ListingDocumentRepository extends JpaRepository<ListingDocument, Long> {
}
