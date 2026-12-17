package com.surplusloop.listing.application;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.audit.AuditService;
import com.surplusloop.contracts.audit.EntityType;
import com.surplusloop.contracts.events.ListingPublishedEvent;
import com.surplusloop.contracts.events.ListingWithdrawnEvent;
import com.surplusloop.contracts.file.FileStorageService;
import com.surplusloop.contracts.file.StoredFileInfo;
import com.surplusloop.contracts.listing.ListingDisplayStatus;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.contracts.user.Role;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.contracts.user.UserSummary;
import com.surplusloop.listing.api.dto.*;
import com.surplusloop.listing.domain.*;
import com.surplusloop.listing.infrastructure.ListingRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Core listing application service.
 * // AI-assisted: docs/ai-log/seyyidziya.md#AI-seyyidziya-05
 */
@Service
public class ListingServiceImpl implements ListingService {

    private static final Set<String> PHOTO_TYPES = Set.of("image/jpeg", "image/png");
    private static final Set<String> DOCUMENT_TYPES = Set.of("application/pdf");

    private final ListingRepository listingRepository;
    private final StockService stockService;
    private final FileStorageService fileStorageService;
    private final AuditService auditService;
    private final CurrentUserProvider currentUserProvider;
    private final UserQueryService userQueryService;
    private final ListingMapper mapper;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public ListingServiceImpl(ListingRepository listingRepository,
                              StockService stockService,
                              FileStorageService fileStorageService,
                              AuditService auditService,
                              CurrentUserProvider currentUserProvider,
                              UserQueryService userQueryService,
                              ListingMapper mapper,
                              ApplicationEventPublisher eventPublisher,
                              Clock clock) {
        this.listingRepository = listingRepository;
        this.stockService = stockService;
        this.fileStorageService = fileStorageService;
        this.auditService = auditService;
        this.currentUserProvider = currentUserProvider;
        this.userQueryService = userQueryService;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ListingDetailResponse create(CreateListingRequest req) {
        Long sellerId = currentUserProvider.currentUserId();
        UserSummary user = userQueryService.getSummary(sellerId);
        if (!user.active()) {
            throw new ForbiddenException("ACCOUNT_SUSPENDED", "Askıdaki kullanıcı ilan oluşturamaz.");
        }
        if (user.companyId() == null) {
            throw new ValidationException("İlan oluşturmak için bir şirkete bağlı olmalısınız.");
        }
        if (req.minOrderTon().compareTo(req.totalQuantityTon()) > 0) {
            throw new ValidationException("Minimum sipariş miktarı toplam miktardan büyük olamaz.");
        }

        RebarSpecification spec = new RebarSpecification(
                req.diameterMm(), req.steelGrade(), req.lengthType(),
                req.avgLengthM(), req.materialCondition(), req.hasMillCertificate()
        );
        Listing listing = Listing.createDraft(
                sellerId, user.companyId(), req.title().trim(), req.description(),
                spec, req.minOrderTon(), req.unitPriceTry(),
                req.city().trim(), req.district().trim(), req.addressLine(),
                req.latitude(), req.longitude(), req.ownershipDeclared()
        );
        Listing saved = listingRepository.save(listing);
        stockService.initialize(saved.getId(), req.totalQuantityTon());
        auditService.record(EntityType.LISTING, saved.getId(), null,
                ListingLifecycle.DRAFT.name(), sellerId, "İlan taslağı oluşturuldu");

        StockSnapshot stock = stockService.get(saved.getId());
        return mapper.toDetail(saved, stock, true);
    }

    @Override
    @Transactional
    public ListingDetailResponse update(Long id, UpdateListingRequest req) {
        Listing listing = findWithMediaOrThrow(id);
        Long userId = currentUserProvider.currentUserId();
        ensureOwner(listing, userId);

        List<String> changedFields = new ArrayList<>();
        if (listing.updateTitle(req.title().trim())) {
            changedFields.add("title");
        }
        if (listing.updateDescription(req.description())) {
            changedFields.add("description");
        }
        RebarSpecification spec = new RebarSpecification(
                req.diameterMm(), req.steelGrade(), req.lengthType(),
                req.avgLengthM(), req.materialCondition(), req.hasMillCertificate()
        );
        changedFields.addAll(listing.updateSpecification(spec));
        if (listing.updateMinOrderTon(req.minOrderTon())) {
            changedFields.add("minOrderTon");
        }
        if (listing.updateUnitPriceTry(req.unitPriceTry())) {
            changedFields.add("unitPriceTry");
        }
        changedFields.addAll(listing.updateLocation(
                req.city().trim(), req.district().trim(), req.addressLine(),
                req.latitude(), req.longitude()
        ));
        if (listing.updateOwnershipDeclared(req.ownershipDeclared())) {
            changedFields.add("ownershipDeclared");
        }

        StockSnapshot currentStock = stockService.get(id);
        if (currentStock.totalTon().compareTo(req.totalQuantityTon()) != 0) {
            listing.state().ensureEditable("totalQuantityTon");
            stockService.changeTotal(id, req.totalQuantityTon());
            changedFields.add("totalQuantityTon");
        }

        if (!changedFields.isEmpty()) {
            String lc = listing.getLifecycle().name();
            auditService.record(EntityType.LISTING, id, lc, lc, userId,
                    "İlan güncellendi: " + String.join(", ", changedFields));
        }

        StockSnapshot updatedStock = stockService.get(id);
        return mapper.toDetail(listing, updatedStock, true);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Listing listing = findWithMediaOrThrow(id);
        ensureOwner(listing, currentUserProvider.currentUserId());
        listing.ensureDeletable();
        listingRepository.delete(listing);
    }

    @Override
    @Transactional
    public ListingDetailResponse publish(Long id) {
        Listing listing = findWithMediaOrThrow(id);
        Long userId = currentUserProvider.currentUserId();
        ensureOwner(listing, userId);

        ListingLifecycle from = listing.getLifecycle();
        StockSnapshot stock = stockService.get(id);
        listing.publish(stock, Instant.now(clock));

        auditService.record(EntityType.LISTING, id, from.name(),
                listing.getLifecycle().name(), userId, "İlan yayınlandı");
        eventPublisher.publishEvent(new ListingPublishedEvent(id, listing.getSellerId()));
        return mapper.toDetail(listing, stock, true);
    }

    @Override
    @Transactional
    public ListingDetailResponse withdraw(Long id) {
        Listing listing = findWithMediaOrThrow(id);
        Long userId = currentUserProvider.currentUserId();
        ensureOwner(listing, userId);

        ListingLifecycle from = listing.getLifecycle();
        StockSnapshot stock = stockService.get(id);
        listing.withdraw(stock);

        auditService.record(EntityType.LISTING, id, from.name(),
                listing.getLifecycle().name(), userId, "İlan yayından kaldırıldı");
        eventPublisher.publishEvent(new ListingWithdrawnEvent(id, listing.getSellerId()));
        return mapper.toDetail(listing, stock, true);
    }

    @Override
    @Transactional
    public ListingDetailResponse republish(Long id) {
        Listing listing = findWithMediaOrThrow(id);
        Long userId = currentUserProvider.currentUserId();
        ensureOwner(listing, userId);

        ListingLifecycle from = listing.getLifecycle();
        StockSnapshot stock = stockService.get(id);
        listing.republish(stock);

        auditService.record(EntityType.LISTING, id, from.name(),
                listing.getLifecycle().name(), userId, "İlan yeniden yayınlandı");
        eventPublisher.publishEvent(new ListingPublishedEvent(id, listing.getSellerId()));
        return mapper.toDetail(listing, stock, true);
    }

    @Override
    @Transactional
    public void closeBySoldOut(Long listingId) {
        Listing listing = listingRepository.findById(listingId)
                .orElseThrow(() -> new NotFoundException("Listing " + listingId + " not found"));
        if (listing.getLifecycle() == ListingLifecycle.CLOSED) {
            return;
        }
        ListingLifecycle from = listing.getLifecycle();
        listing.close();
        auditService.record(EntityType.LISTING, listingId, from.name(),
                ListingLifecycle.CLOSED.name(), null, "Stok tükendi (ListingSoldOutEvent)");
    }

    @Override
    @Transactional(readOnly = true)
    public ListingDetailResponse getDetail(Long id) {
        Listing listing = findWithMediaOrThrow(id);
        boolean isOwner = isCurrentUserOwner(listing);
        boolean isAdmin = currentUserProvider.isAuthenticated() && currentUserProvider.hasRole(Role.ADMIN);
        boolean isHidden = listing.getLifecycle() == ListingLifecycle.DRAFT
                || listing.getLifecycle() == ListingLifecycle.WITHDRAWN;
        if (isHidden && !isOwner && !isAdmin) {
            throw new NotFoundException("Listing " + id + " not found");
        }
        StockSnapshot stock = stockService.get(id);
        return mapper.toDetail(listing, stock, isOwner);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingDetailResponse> mine(ListingDisplayStatus displayStatus) {
        Long sellerId = currentUserProvider.currentUserId();
        List<Listing> listings = listingRepository.findBySellerIdOrderByCreatedAtDesc(sellerId);
        if (listings.isEmpty()) {
            return List.of();
        }
        Map<Long, StockSnapshot> stocks = stockService.getAll(listings.stream().map(Listing::getId).toList());
        return listings.stream()
                .map(l -> mapper.toDetail(l, stocks.get(l.getId()), true))
                .filter(d -> displayStatus == null || d.displayStatus() == displayStatus)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ListingDetailResponse> latest(int limit) {
        List<Listing> listings = listingRepository.findByLifecycleOrderByPublishedAtDesc(
                ListingLifecycle.PUBLISHED, PageRequest.of(0, limit));
        if (listings.isEmpty()) {
            return List.of();
        }
        Map<Long, StockSnapshot> stocks = stockService.getAll(listings.stream().map(Listing::getId).toList());
        return listings.stream()
                .map(l -> mapper.toDetail(l, stocks.get(l.getId()), isCurrentUserOwner(l)))
                .toList();
    }

    @Override
    public ListingMetaResponse meta() {
        return new ListingMetaResponse(
                RebarDiameter.ALLOWED_LIST,
                Arrays.stream(SteelGrade.values())
                        .map(g -> new ListingMetaResponse.OptionItem(g.name(), g.getLabel())).toList(),
                Arrays.stream(LengthType.values())
                        .map(t -> new ListingMetaResponse.OptionItem(t.name(), t.getLabel())).toList(),
                Arrays.stream(MaterialCondition.values())
                        .map(c -> new ListingMetaResponse.OptionItem(c.name(), c.getLabel())).toList(),
                Arrays.stream(DocType.values())
                        .map(d -> new ListingMetaResponse.OptionItem(d.name(), d.getLabel())).toList()
        );
    }

    @Override
    @Transactional
    public ListingPhotoDto addPhoto(Long listingId, MultipartFile file) {
        Listing listing = findWithMediaOrThrow(listingId);
        Long userId = currentUserProvider.currentUserId();
        ensureOwner(listing, userId);

        listing.state().ensureEditable("photos");
        if (listing.getPhotos().size() >= Listing.MAX_PHOTOS) {
            throw new ConflictException("MAX_PHOTOS_EXCEEDED",
                    "Bir ilana en fazla " + Listing.MAX_PHOTOS + " fotoğraf eklenebilir.");
        }
        StoredFileInfo stored = fileStorageService.store(file, userId);
        if (!PHOTO_TYPES.contains(stored.contentType())) {
            throw new ValidationException("UNSUPPORTED_FILE_TYPE",
                    "Fotoğraf olarak yalnızca JPEG veya PNG yüklenebilir.");
        }
        ListingPhoto photo = listing.addPhoto(stored.id());
        listingRepository.flush();
        return mapper.toPhotoDto(photo);
    }

    @Override
    @Transactional
    public void deletePhoto(Long listingId, Long photoId) {
        Listing listing = findWithMediaOrThrow(listingId);
        ensureOwner(listing, currentUserProvider.currentUserId());
        listing.removePhoto(photoId);
    }

    @Override
    @Transactional
    public ListingDocumentDto addDocument(Long listingId, MultipartFile file, DocType docType) {
        Listing listing = findWithMediaOrThrow(listingId);
        Long userId = currentUserProvider.currentUserId();
        ensureOwner(listing, userId);

        listing.state().ensureEditable("documents");
        StoredFileInfo stored = fileStorageService.store(file, userId);
        if (!DOCUMENT_TYPES.contains(stored.contentType())) {
            throw new ValidationException("UNSUPPORTED_FILE_TYPE",
                    "Belge olarak yalnızca PDF yüklenebilir.");
        }
        ListingDocument doc = listing.addDocument(stored.id(), docType);
        listingRepository.flush();
        return mapper.toDocumentDto(doc);
    }

    private Listing findWithMediaOrThrow(Long id) {
        return listingRepository.findWithMediaById(id)
                .orElseThrow(() -> new NotFoundException("Listing " + id + " not found"));
    }

    private void ensureOwner(Listing listing, Long userId) {
        if (!Objects.equals(listing.getSellerId(), userId)) {
            throw new ForbiddenException("FORBIDDEN", "Bu ilan üzerinde işlem yapma yetkiniz yok.");
        }
    }

    private boolean isCurrentUserOwner(Listing listing) {
        return currentUserProvider.isAuthenticated()
                && Objects.equals(listing.getSellerId(), currentUserProvider.currentUserId());
    }
}
