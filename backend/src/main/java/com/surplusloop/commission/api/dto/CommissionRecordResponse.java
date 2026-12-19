package com.surplusloop.commission.api.dto;

import com.surplusloop.commission.domain.CommissionPayer;
import com.surplusloop.commission.domain.CommissionRecordStatus;
import com.surplusloop.commission.domain.CommissionStrategyType;

import java.math.BigDecimal;
import java.time.Instant;

public record CommissionRecordResponse(
        Long id,
        Long agreementId,
        BigDecimal baseAmountTry,
        BigDecimal commissionAmountTry,
        CommissionStrategyType strategyType,
        String parametersJson,
        CommissionPayer payer,
        CommissionRecordStatus status,
        Instant calculatedAt
) {}
