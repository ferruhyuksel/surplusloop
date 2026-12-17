package com.surplusloop.listing.domain;

import com.surplusloop.common.BaseEntity;
import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.listing.domain.state.ListingLifecycleState;
import com.surplusloop.listing.domain.state.ListingStateFactory;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Listing aggregate root. Content and lifecycle live here; quantities live in StockService (Emircan).
 * // AI-assisted: docs/ai-log/seyyidziya.md#AI-seyyidziya-05
 */
@Entity
@Table(name = "listings")
public class Listing extends BaseEntity {

    public static final int MAX_PHOTOS = 8;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Column(name = "company_id", nullable = false)
    private Long companyId;

    @Column(name = "title", nullable = false, length = 120)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Embedded
    private RebarSpecification specification;

    @Column(name = "min_order_ton", nullable = false, precision = 12, scale = 3)
    private BigDecimal minOrderTon;

    @Column(name = "unit_price_try", nullable = false, precision = 14, scale = 2)
    private BigDecimal unitPriceTry;

    @Column(name = "city", nullable = false, length = 50)
    private String city;

    @Column(name = "district", nullable = false, length = 50)
    private String district;

    @Column(name = "address_line", length = 250)
    private String addressLine;

    @Column(name = "latitude", precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(name = "ownership_declared", nullable = false)
    private boolean ownershipDeclared;

    @Enumerated(EnumType.STRING)
    @Column(name = "lifecycle", nullable = false, length = 20)
    private ListingLifecycle lifecycle;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @OneToMany(mappedBy = "listing", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC, id ASC")
    private List<ListingPhoto> photos = new ArrayList<>();

    @OneToMany(mappedBy = "listing", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ListingDocument> documents = new ArrayList<>();

    protected Listing() {
    }

    public static Listing createDraft(Long sellerId, Long companyId, String title, String description,
                                      RebarSpecification specification, BigDecimal minOrderTon,
                                      BigDecimal unitPriceTry, String city, String district,
                                      String addressLine, BigDecimal latitude, BigDecimal longitude,
                                      boolean ownershipDeclared) {
        Listing l = new Listing();
        l.sellerId = Objects.requireNonNull(sellerId, "sellerId is required");
        l.companyId = Objects.requireNonNull(companyId, "companyId is required");
        l.title = title;
        l.description = description;
        l.specification = specification;
        l.minOrderTon = minOrderTon;
        l.unitPriceTry = unitPriceTry;
        l.city = city;
        l.district = district;
        l.addressLine = addressLine;
        l.latitude = latitude;
        l.longitude = longitude;
        l.ownershipDeclared = ownershipDeclared;
        l.lifecycle = ListingLifecycle.DRAFT;
        return l;
    }

    public ListingLifecycleState state() {
        return ListingStateFactory.of(this.lifecycle);
    }

    public boolean updateTitle(String newTitle) {
        if (!Objects.equals(this.title, newTitle)) {
            state().ensureEditable("title");
            this.title = newTitle;
            return true;
        }
        return false;
    }

    public boolean updateDescription(String newDescription) {
        if (!Objects.equals(this.description, newDescription)) {
            state().ensureEditable("description");
            this.description = newDescription;
            return true;
        }
        return false;
    }

    public List<String> updateSpecification(RebarSpecification newSpec) {
        List<String> changed = new ArrayList<>();
        if (!Objects.equals(this.specification.getDiameterMm(), newSpec.getDiameterMm())) {
            state().ensureEditable("diameterMm");
            changed.add("diameterMm");
        }
        if (!Objects.equals(this.specification.getSteelGrade(), newSpec.getSteelGrade())) {
            state().ensureEditable("steelGrade");
            changed.add("steelGrade");
        }
        if (!Objects.equals(this.specification.getLengthType(), newSpec.getLengthType())) {
            state().ensureEditable("lengthType");
            changed.add("lengthType");
        }
        if (compareNullable(this.specification.getAvgLengthM(), newSpec.getAvgLengthM()) != 0) {
            state().ensureEditable("avgLengthM");
            changed.add("avgLengthM");
        }
        if (!Objects.equals(this.specification.getMaterialCondition(), newSpec.getMaterialCondition())) {
            state().ensureEditable("materialCondition");
            changed.add("materialCondition");
        }
        if (this.specification.isHasMillCertificate() != newSpec.isHasMillCertificate()) {
            state().ensureEditable("hasMillCertificate");
            changed.add("hasMillCertificate");
        }
        this.specification = newSpec;
        return changed;
    }

    public boolean updateMinOrderTon(BigDecimal newMinOrderTon) {
        if (this.minOrderTon.compareTo(newMinOrderTon) != 0) {
            state().ensureEditable("minOrderTon");
            this.minOrderTon = newMinOrderTon;
            return true;
        }
        return false;
    }

    public boolean updateUnitPriceTry(BigDecimal newUnitPriceTry) {
        if (this.unitPriceTry.compareTo(newUnitPriceTry) != 0) {
            state().ensureEditable("unitPriceTry");
            this.unitPriceTry = newUnitPriceTry;
            return true;
        }
        return false;
    }

    public List<String> updateLocation(String newCity, String newDistrict, String newAddressLine,
                                       BigDecimal newLat, BigDecimal newLng) {
        List<String> changed = new ArrayList<>();
        if (!Objects.equals(this.city, newCity)) {
            state().ensureEditable("city");
            this.city = newCity;
            changed.add("city");
        }
        if (!Objects.equals(this.district, newDistrict)) {
            state().ensureEditable("district");
            this.district = newDistrict;
            changed.add("district");
        }
        if (!Objects.equals(this.addressLine, newAddressLine)) {
            state().ensureEditable("addressLine");
            this.addressLine = newAddressLine;
            changed.add("addressLine");
        }
        if (compareNullable(this.latitude, newLat) != 0) {
            state().ensureEditable("latitude");
            this.latitude = newLat;
            changed.add("latitude");
        }
        if (compareNullable(this.longitude, newLng) != 0) {
            state().ensureEditable("longitude");
            this.longitude = newLng;
            changed.add("longitude");
        }
        return changed;
    }

    public boolean updateOwnershipDeclared(boolean declared) {
        if (this.ownershipDeclared != declared) {
            state().ensureEditable("ownershipDeclared");
            this.ownershipDeclared = declared;
            return true;
        }
        return false;
    }

    public void publish(StockSnapshot stock, Instant now) {
        state().publish(this, stock, now);
    }

    public void withdraw(StockSnapshot stock) {
        state().withdraw(this, stock);
    }

    public void republish(StockSnapshot stock) {
        state().republish(this, stock);
    }

    public void close() {
        state().close(this);
    }

    public void ensureDeletable() {
        state().ensureDeletable(this);
    }

    public void markPublished(Instant now) {
        this.lifecycle = ListingLifecycle.PUBLISHED;
        if (this.publishedAt == null) {
            this.publishedAt = now;
        }
    }

    public void transitionTo(ListingLifecycle next) {
        this.lifecycle = next;
    }

    public ListingPhoto addPhoto(Long fileId) {
        state().ensureEditable("photos");
        if (photos.size() >= MAX_PHOTOS) {
            throw new ConflictException("MAX_PHOTOS_EXCEEDED",
                    "Bir ilana en fazla " + MAX_PHOTOS + " fotoğraf eklenebilir.");
        }
        int nextOrder = photos.stream().mapToInt(ListingPhoto::getSortOrder).max().orElse(-1) + 1;
        ListingPhoto photo = new ListingPhoto(this, fileId, nextOrder);
        photos.add(photo);
        return photo;
    }

    public void removePhoto(Long photoId) {
        state().ensureEditable("photos");
        ListingPhoto target = photos.stream()
                .filter(p -> Objects.equals(p.getId(), photoId))
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Photo " + photoId + " not found"));
        if (this.lifecycle == ListingLifecycle.PUBLISHED && photos.size() <= 1) {
            throw new ConflictException("PHOTO_REQUIRED",
                    "Yayındaki ilanın son fotoğrafı silinemez.");
        }
        photos.remove(target);
    }

    public ListingDocument addDocument(Long fileId, DocType docType) {
        state().ensureEditable("documents");
        ListingDocument doc = new ListingDocument(this, fileId, docType);
        documents.add(doc);
        return doc;
    }

    public Long getCoverPhotoFileId() {
        return photos.isEmpty() ? null : photos.get(0).getFileId();
    }

    private static int compareNullable(BigDecimal a, BigDecimal b) {
        if (a == null && b == null) return 0;
        if (a == null || b == null) return 1;
        return a.compareTo(b);
    }

    public Long getId() { return id; }
    public Long getSellerId() { return sellerId; }
    public Long getCompanyId() { return companyId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public RebarSpecification getSpecification() { return specification; }
    public BigDecimal getMinOrderTon() { return minOrderTon; }
    public BigDecimal getUnitPriceTry() { return unitPriceTry; }
    public String getCity() { return city; }
    public String getDistrict() { return district; }
    public String getAddressLine() { return addressLine; }
    public BigDecimal getLatitude() { return latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public boolean isOwnershipDeclared() { return ownershipDeclared; }
    public ListingLifecycle getLifecycle() { return lifecycle; }
    public Instant getPublishedAt() { return publishedAt; }
    public Long getVersion() { return version; }
    public List<ListingPhoto> getPhotos() { return Collections.unmodifiableList(photos); }
    public List<ListingDocument> getDocuments() { return Collections.unmodifiableList(documents); }
}
