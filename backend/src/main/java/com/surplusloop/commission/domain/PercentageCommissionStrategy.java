package com.surplusloop.commission.domain;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PercentageCommissionStrategy implements CommissionStrategy {

    @Override
    public CommissionStrategyType type() {
        return CommissionStrategyType.PERCENTAGE;
    }

    @Override
    public void validateParameters(JsonNode parameters) {
        CommissionStrategy.requireValidRate(parameters, "rate");
    }

    @Override
    public BigDecimal calculate(BigDecimal baseAmountTry, JsonNode parameters) {
        CommissionStrategy.requirePositiveAmount(baseAmountTry);
        BigDecimal rate = CommissionStrategy.requireValidRate(parameters, "rate");
        return baseAmountTry.multiply(rate).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
