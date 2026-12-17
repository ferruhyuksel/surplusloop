package com.surplusloop.listing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.math.BigDecimal;
import java.util.Objects;

@Embeddable
public class RebarSpecification {

    @Column(name = "diameter_mm", nullable = false)
    private Integer diameterMm;

    @Enumerated(EnumType.STRING)
    @Column(name = "steel_grade", nullable = false, length = 10)
    private SteelGrade steelGrade;

    @Enumerated(EnumType.STRING)
    @Column(name = "length_type", nullable = false, length = 20)
    private LengthType lengthType;

    @Column(name = "avg_length_m", precision = 5, scale = 2)
    private BigDecimal avgLengthM;

    @Enumerated(EnumType.STRING)
    @Column(name = "material_condition", nullable = false, length = 30)
    private MaterialCondition materialCondition;

    @Column(name = "has_mill_certificate", nullable = false)
    private boolean hasMillCertificate;

    protected RebarSpecification() {
    }

    public RebarSpecification(Integer diameterMm, SteelGrade steelGrade, LengthType lengthType,
                              BigDecimal avgLengthM, MaterialCondition materialCondition,
                              boolean hasMillCertificate) {
        this.diameterMm = Objects.requireNonNull(diameterMm, "diameterMm is required");
        this.steelGrade = Objects.requireNonNull(steelGrade, "steelGrade is required");
        this.lengthType = Objects.requireNonNull(lengthType, "lengthType is required");
        this.avgLengthM = lengthType == LengthType.CUT_PIECES ? avgLengthM : null;
        this.materialCondition = Objects.requireNonNull(materialCondition, "materialCondition is required");
        this.hasMillCertificate = hasMillCertificate;
    }

    public boolean isComplete() {
        if (!RebarDiameter.isValid(diameterMm) || steelGrade == null || lengthType == null || materialCondition == null) {
            return false;
        }
        if (lengthType == LengthType.CUT_PIECES) {
            return avgLengthM != null
                    && avgLengthM.compareTo(new BigDecimal("0.5")) >= 0
                    && avgLengthM.compareTo(new BigDecimal("12")) <= 0;
        }
        return true;
    }

    public Integer getDiameterMm() {
        return diameterMm;
    }

    public SteelGrade getSteelGrade() {
        return steelGrade;
    }

    public LengthType getLengthType() {
        return lengthType;
    }

    public BigDecimal getAvgLengthM() {
        return avgLengthM;
    }

    public MaterialCondition getMaterialCondition() {
        return materialCondition;
    }

    public boolean isHasMillCertificate() {
        return hasMillCertificate;
    }
}
