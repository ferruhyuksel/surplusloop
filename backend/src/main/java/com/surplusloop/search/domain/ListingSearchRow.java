package com.surplusloop.search.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.Instant;

/** {@code v_listing_search} görünümünün salt-okunur satırı (Polat). */
@Getter
@Entity
@Immutable
@Table(name = "v_listing_search")
@NoArgsConstructor
public class ListingSearchRow {

    @Id
    private Long id;

    @Column(name = "seller_id")
    private Long sellerId;

    @Column(name = "seller_company_name")
    private String sellerCompanyName;

    private String title;
    private String description;

    @Column(name = "diameter_mm")
    private Integer diameterMm;

    @Column(name = "steel_grade")
    private String steelGrade;

    @Column(name = "length_type")
    private String lengthType;

    @Column(name = "avg_length_m")
    private BigDecimal avgLengthM;

    @Column(name = "material_condition")
    private String materialCondition;

    @Column(name = "has_mill_certificate")
    private Boolean hasMillCertificate;

    private String city;
    private String district;

    @Column(name = "unit_price_try")
    private BigDecimal unitPriceTry;

    @Column(name = "min_order_ton")
    private BigDecimal minOrderTon;

    private String lifecycle;

    @Column(name = "published_at")
    private Instant publishedAt;

    @Column(name = "total_ton")
    private BigDecimal totalTon;

    @Column(name = "reserved_ton")
    private BigDecimal reservedTon;

    @Column(name = "sold_ton")
    private BigDecimal soldTon;

    @Column(name = "available_ton")
    private BigDecimal availableTon;

    @Column(name = "cover_photo_file_id")
    private Long coverPhotoFileId;
}
