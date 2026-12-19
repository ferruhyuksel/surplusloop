package com.surplusloop.commission.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "commission_records")
public class CommissionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "agreement_id", nullable = false, unique = true)
    private Long agreementId;

    @Column(name = "base_amount_try", nullable = false, precision = 14, scale = 2)
    private BigDecimal baseAmountTry;

    @Column(name = "commission_amount_try", nullable = false, precision = 14, scale = 2)
    private BigDecimal commissionAmountTry;

    @Enumerated(EnumType.STRING)
    @Column(name = "strategy_type", nullable = false, length = 30)
    private CommissionStrategyType strategyType;

    @Column(name = "parameters_json", nullable = false, columnDefinition = "TEXT")
    private String parametersJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "payer", nullable = false, length = 10)
    private CommissionPayer payer;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private CommissionRecordStatus status;

    @Column(name = "calculated_at", nullable = false)
    private Instant calculatedAt;

    public CommissionRecord(Long agreementId,
                            BigDecimal baseAmountTry,
                            BigDecimal commissionAmountTry,
                            CommissionStrategyType strategyType,
                            String parametersJson,
                            CommissionPayer payer,
                            CommissionRecordStatus status,
                            Instant calculatedAt) {
        this.agreementId = agreementId;
        this.baseAmountTry = baseAmountTry;
        this.commissionAmountTry = commissionAmountTry;
        this.strategyType = strategyType;
        this.parametersJson = parametersJson;
        this.payer = payer;
        this.status = status;
        this.calculatedAt = calculatedAt;
    }

    public void markFinal() {
        this.status = CommissionRecordStatus.FINAL;
    }

    public void markVoided() {
        this.status = CommissionRecordStatus.VOIDED;
    }
}
