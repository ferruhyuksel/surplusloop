package com.surplusloop.commission.domain;

import com.fasterxml.jackson.databind.JsonNode;
import com.surplusloop.common.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class TieredCommissionStrategy implements CommissionStrategy {

    @Override
    public CommissionStrategyType type() {
        return CommissionStrategyType.TIERED;
    }

    @Override
    public void validateParameters(JsonNode parameters) {
        if (parameters == null || !parameters.has("tiers") || !parameters.get("tiers").isArray()) {
            throw new ValidationException("Parameter 'tiers' must be a non-empty array");
        }
        JsonNode tiers = parameters.get("tiers");
        if (tiers.isEmpty()) {
            throw new ValidationException("At least one tier is required");
        }

        BigDecimal previousUpTo = null;
        for (int i = 0; i < tiers.size(); i++) {
            JsonNode tier = tiers.get(i);
            CommissionStrategy.requireValidRate(tier, "rate");

            boolean isLast = (i == tiers.size() - 1);
            JsonNode upToNode = tier.get("upTo");

            if (isLast) {
                if (upToNode != null && !upToNode.isNull()) {
                    throw new ValidationException("Last tier must have upTo set to null");
                }
            } else {
                if (upToNode == null || upToNode.isNull() || !upToNode.isNumber()) {
                    throw new ValidationException("Non-final tiers must have a numeric 'upTo' value");
                }
                BigDecimal upTo = upToNode.decimalValue();
                if (upTo.signum() <= 0) {
                    throw new ValidationException("Tier 'upTo' must be greater than zero");
                }
                if (previousUpTo != null && upTo.compareTo(previousUpTo) <= 0) {
                    throw new ValidationException("Tier 'upTo' values must be strictly increasing");
                }
                previousUpTo = upTo;
            }
        }
    }

    @Override
    public BigDecimal calculate(BigDecimal baseAmountTry, JsonNode parameters) {
        CommissionStrategy.requirePositiveAmount(baseAmountTry);
        validateParameters(parameters);

        for (JsonNode tier : parameters.get("tiers")) {
            JsonNode upToNode = tier.get("upTo");
            BigDecimal rate = tier.get("rate").decimalValue();
            if (upToNode == null || upToNode.isNull() || baseAmountTry.compareTo(upToNode.decimalValue()) <= 0) {
                return baseAmountTry.multiply(rate).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
            }
        }
        throw new ValidationException("No matching commission tier found");
    }
}
