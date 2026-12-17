package com.surplusloop.listing.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "listing_documents")
public class ListingDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "listing_id", nullable = false)
    private Listing listing;

    @Column(name = "file_id", nullable = false)
    private Long fileId;

    @Enumerated(EnumType.STRING)
    @Column(name = "doc_type", nullable = false, length = 30)
    private DocType docType;

    protected ListingDocument() {
    }

    public ListingDocument(Listing listing, Long fileId, DocType docType) {
        this.listing = listing;
        this.fileId = fileId;
        this.docType = docType;
    }

    public Long getId() { return id; }
    public Listing getListing() { return listing; }
    public Long getFileId() { return fileId; }
    public DocType getDocType() { return docType; }
}
