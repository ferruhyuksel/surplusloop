package com.surplusloop.listing.api;

import com.surplusloop.contracts.listing.ListingDisplayStatus;
import com.surplusloop.listing.api.dto.*;
import com.surplusloop.listing.application.ListingService;
import com.surplusloop.listing.domain.DocType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/listings")
@Validated
public class ListingController {

    private final ListingService listingService;

    public ListingController(ListingService listingService) {
        this.listingService = listingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SELLER')")
    public ListingDetailResponse create(@Valid @RequestBody CreateListingRequest request) {
        return listingService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SELLER')")
    public ListingDetailResponse update(@PathVariable Long id,
                                        @Valid @RequestBody UpdateListingRequest request) {
        return listingService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SELLER')")
    public void delete(@PathVariable Long id) {
        listingService.delete(id);
    }

    @PostMapping("/{id}/publish")
    @PreAuthorize("hasRole('SELLER')")
    public ListingDetailResponse publish(@PathVariable Long id) {
        return listingService.publish(id);
    }

    @PostMapping("/{id}/withdraw")
    @PreAuthorize("hasRole('SELLER')")
    public ListingDetailResponse withdraw(@PathVariable Long id) {
        return listingService.withdraw(id);
    }

    @PostMapping("/{id}/republish")
    @PreAuthorize("hasRole('SELLER')")
    public ListingDetailResponse republish(@PathVariable Long id) {
        return listingService.republish(id);
    }

    @GetMapping("/{id}")
    public ListingDetailResponse getDetail(@PathVariable Long id) {
        return listingService.getDetail(id);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('SELLER')")
    public List<ListingDetailResponse> mine(
            @RequestParam(required = false) ListingDisplayStatus displayStatus) {
        return listingService.mine(displayStatus);
    }

    @GetMapping("/latest")
    public List<ListingDetailResponse> latest(
            @RequestParam(defaultValue = "6") @Min(1) @Max(24) int limit) {
        return listingService.latest(limit);
    }

    @GetMapping("/meta")
    public ListingMetaResponse meta() {
        return listingService.meta();
    }

    @PostMapping(value = "/{id}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SELLER')")
    public ListingPhotoDto addPhoto(@PathVariable Long id,
                                    @RequestPart("file") MultipartFile file) {
        return listingService.addPhoto(id, file);
    }

    @DeleteMapping("/{id}/photos/{photoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SELLER')")
    public void deletePhoto(@PathVariable Long id, @PathVariable Long photoId) {
        listingService.deletePhoto(id, photoId);
    }

    @PostMapping(value = "/{id}/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SELLER')")
    public ListingDocumentDto addDocument(@PathVariable Long id,
                                          @RequestPart("file") MultipartFile file,
                                          @RequestParam("docType") DocType docType) {
        return listingService.addDocument(id, file, docType);
    }
}
