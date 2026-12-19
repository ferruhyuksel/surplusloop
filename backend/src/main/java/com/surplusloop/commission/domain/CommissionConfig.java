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

import java.time.Instant;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "commission_configs")
public class CommissionConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "strategy_type", nullable = false, length = 30)
    private CommissionStrategyType strategyType;

    @Column(name = "parameters_json", nullable = false, columnDefinition = "TEXT")
    private String parametersJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "payer", nullable = false, length = 10)
    private CommissionPayer payer;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "valid_from", nullable = false)
    private Instant validFrom;

    @Column(name = "created_by")
    private Long createdBy;

    public CommissionConfig(CommissionStrategyType strategyType,
                            String parametersJson,
                            CommissionPayer payer,
                            boolean active,
                            Instant validFrom,
                            Long createdBy) {
        this.strategyType = strategyType;
        this.parametersJson = parametersJson;
        this.payer = payer;
        this.active = active;
        this.validFrom = validFrom;
        this.createdBy = createdBy;
    }

    public void deactivate() {
        this.active = false;
    }
}
