package com.surplusloop.listing.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "listing_photos")
public class ListingPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;

    @Column(name = "file_id", nullable = false)
    private Long fileId;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    protected ListingPhoto() {
    }

    public ListingPhoto(Listing listing, Long fileId, int sortOrder) {
        this.listing = listing;
        this.fileId = fileId;
        this.sortOrder = sortOrder;
    }

    public Long getId() { return id; }
    public Listing getListing() { return listing; }
    public Long getFileId() { return fileId; }
    public int getSortOrder() { return sortOrder; }
}
