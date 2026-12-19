package com.surplusloop.search.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/** Alıcının kayıtlı araması (tablo: saved_searches). */
@Getter
@Setter
@Entity
@Table(name = "saved_searches")
@NoArgsConstructor
public class SavedSearch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "diameter_mm")
    private Integer diameterMm;

    @Column(name = "steel_grade", length = 10)
    private String steelGrade;

    @Column(name = "material_condition", length = 30)
    private String materialCondition;

    @Column(name = "length_type", length = 20)
    private String lengthType;

    @Column(length = 50)
    private String city;

    @Column(name = "min_quantity_ton", precision = 12, scale = 3)
    private BigDecimal minQuantityTon;

    @Column(name = "max_unit_price_try", precision = 14, scale = 2)
    private BigDecimal maxUnitPriceTry;

    @Column(name = "has_mill_certificate")
    private Boolean hasMillCertificate;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    /** Kayıtlı aramayı ortak ölçüt nesnesine çevirir (matcher ile spec aynı kuralı kullanır). */
    public ListingSearchCriteria toCriteria() {
        return new ListingSearchCriteria(null,
                diameterMm == null ? null : List.of(diameterMm),
                steelGrade,
                materialCondition == null ? null : List.of(materialCondition),
                lengthType, city, null, minQuantityTon, maxUnitPriceTry, hasMillCertificate);
    }
}
