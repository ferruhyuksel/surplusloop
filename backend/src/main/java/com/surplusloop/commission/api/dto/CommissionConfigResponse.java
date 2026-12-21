package com.surplusloop.commission.api.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.surplusloop.commission.domain.CommissionPayer;
import com.surplusloop.commission.domain.CommissionStrategyType;

import java.time.Instant;

public record CommissionConfigResponse(
        Long id,
        CommissionStrategyType strategyType,
        JsonNode parameters,
        String parametersJson,
        CommissionPayer payer,
        boolean active,
        Instant validFrom,
        Long createdBy
) {}
