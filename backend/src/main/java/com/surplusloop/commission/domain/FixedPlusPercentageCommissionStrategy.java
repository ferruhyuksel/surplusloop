package com.surplusloop.commission.domain;

import com.fasterxml.jackson.databind.JsonNode;
import com.surplusloop.common.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class FixedPlusPercentageCommissionStrategy implements CommissionStrategy {

    @Override
    public CommissionStrategyType type() {
        return CommissionStrategyType.FIXED_PLUS_PERCENTAGE;
    }

    @Override
    public void validateParameters(JsonNode parameters) {
        requireNonNegativeFixed(parameters);
        CommissionStrategy.requireValidRate(parameters, "rate");
    }

    @Override
    public BigDecimal calculate(BigDecimal baseAmountTry, JsonNode parameters) {
        CommissionStrategy.requirePositiveAmount(baseAmountTry);
        BigDecimal fixed = requireNonNegativeFixed(parameters);
        BigDecimal rate = CommissionStrategy.requireValidRate(parameters, "rate");
        return fixed.add(baseAmountTry.multiply(rate)).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    private BigDecimal requireNonNegativeFixed(JsonNode parameters) {
        if (parameters == null || !parameters.has("fixed") || !parameters.get("fixed").isNumber()) {
            throw new ValidationException("Parameter 'fixed' must be a number");
        }
        BigDecimal fixed = parameters.get("fixed").decimalValue();
        if (fixed.signum() < 0) {
            throw new ValidationException("Fixed commission amount cannot be negative");
        }
        return fixed;
    }
}
