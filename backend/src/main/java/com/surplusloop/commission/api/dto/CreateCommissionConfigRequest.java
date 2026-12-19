package com.surplusloop.commission.api.dto;

import com.fasterxml.jackson.databind.JsonNode;
import com.surplusloop.commission.domain.CommissionPayer;
import com.surplusloop.commission.domain.CommissionStrategyType;
import jakarta.validation.constraints.NotNull;

public record CreateCommissionConfigRequest(
        @NotNull CommissionStrategyType strategyType,
        @NotNull JsonNode parameters,
        @NotNull CommissionPayer payer
) {}
