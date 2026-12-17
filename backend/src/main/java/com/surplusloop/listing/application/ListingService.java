package com.surplusloop.listing.application;

import com.surplusloop.contracts.listing.ListingDisplayStatus;
import com.surplusloop.listing.api.dto.*;
import com.surplusloop.listing.domain.DocType;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface ListingService {
    ListingDetailResponse create(CreateListingRequest request);
    ListingDetailResponse update(Long id, UpdateListingRequest request);
    void delete(Long id);
    ListingDetailResponse publish(Long id);
    ListingDetailResponse withdraw(Long id);
    ListingDetailResponse republish(Long id);
    void closeBySoldOut(Long listingId);
    ListingDetailResponse getDetail(Long id);
    List<ListingDetailResponse> mine(ListingDisplayStatus displayStatus);
    List<ListingDetailResponse> latest(int limit);
    ListingMetaResponse meta();
    ListingPhotoDto addPhoto(Long listingId, MultipartFile file);
    void deletePhoto(Long listingId, Long photoId);
    ListingDocumentDto addDocument(Long listingId, MultipartFile file, DocType docType);
}
