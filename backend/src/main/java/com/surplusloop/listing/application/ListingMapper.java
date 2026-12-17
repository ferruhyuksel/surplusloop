package com.surplusloop.listing.application;

import com.surplusloop.contracts.file.FileStorageService;
import com.surplusloop.contracts.file.StoredFileInfo;
import com.surplusloop.contracts.listing.ListingDisplayStatus;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.listing.api.dto.ListingDetailResponse;
import com.surplusloop.listing.api.dto.ListingDocumentDto;
import com.surplusloop.listing.api.dto.ListingPhotoDto;
import com.surplusloop.listing.domain.Listing;
import com.surplusloop.listing.domain.ListingDocument;
import com.surplusloop.listing.domain.ListingPhoto;
import com.surplusloop.listing.domain.ListingStatusResolver;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ListingMapper {

    private final ListingStatusResolver statusResolver;
    private final UserQueryService userQueryService;
    private final FileStorageService fileStorageService;

    public ListingMapper(ListingStatusResolver statusResolver,
                         UserQueryService userQueryService,
                         FileStorageService fileStorageService) {
        this.statusResolver = statusResolver;
        this.userQueryService = userQueryService;
        this.fileStorageService = fileStorageService;
    }

    public ListingDetailResponse toDetail(Listing listing, StockSnapshot stock, boolean isOwner) {
        String companyName = userQueryService.getSummary(listing.getSellerId()).companyName();
        ListingDisplayStatus displayStatus = statusResolver.resolve(listing.getLifecycle(), stock);
        List<ListingPhotoDto> photos = listing.getPhotos().stream()
                .map(this::toPhotoDto)
                .toList();
        List<ListingDocumentDto> documents = listing.getDocuments().stream()
                .map(this::toDocumentDto)
                .toList();
        String coverUrl = photos.isEmpty() ? null : photos.get(0).url();
        List<String> allowedActions = isOwner ? listing.state().allowedActions(stock) : List.of();

        return new ListingDetailResponse(
                listing.getId(),
                listing.getSellerId(),
                companyName,
                listing.getTitle(),
                listing.getDescription(),
                listing.getSpecification().getDiameterMm(),
                listing.getSpecification().getSteelGrade().name(),
                listing.getSpecification().getLengthType().name(),
                listing.getSpecification().getAvgLengthM(),
                listing.getSpecification().getMaterialCondition().name(),
                listing.getSpecification().isHasMillCertificate(),
                listing.getCity(),
                listing.getDistrict(),
                listing.getAddressLine(),
                listing.getUnitPriceTry(),
                listing.getMinOrderTon(),
                stock == null ? null : stock.availableTon(),
                displayStatus,
                coverUrl,
                listing.getPublishedAt(),
                stock,
                photos,
                documents,
                allowedActions
        );
    }

    public ListingSummary toSummary(Listing listing) {
        String companyName = userQueryService.getSummary(listing.getSellerId()).companyName();
        return new ListingSummary(
                listing.getId(),
                listing.getSellerId(),
                listing.getCompanyId(),
                companyName,
                listing.getTitle(),
                listing.getSpecification().getDiameterMm(),
                listing.getSpecification().getSteelGrade().name(),
                listing.getSpecification().getLengthType().name(),
                listing.getSpecification().getMaterialCondition().name(),
                listing.getSpecification().isHasMillCertificate(),
                listing.getCity(),
                listing.getDistrict(),
                listing.getUnitPriceTry(),
                listing.getMinOrderTon(),
                listing.getLifecycle(),
                listing.getCoverPhotoFileId(),
                listing.getPublishedAt()
        );
    }

    public ListingPhotoDto toPhotoDto(ListingPhoto photo) {
        return new ListingPhotoDto(photo.getId(), "/api/files/" + photo.getFileId());
    }

    public ListingDocumentDto toDocumentDto(ListingDocument doc) {
        StoredFileInfo info = fileStorageService.getInfo(doc.getFileId());
        return new ListingDocumentDto(
                doc.getId(),
                "/api/files/" + doc.getFileId(),
                doc.getDocType().name(),
                info == null ? "Belge" : info.originalName()
        );
    }
}
