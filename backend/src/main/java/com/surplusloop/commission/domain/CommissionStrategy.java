package com.surplusloop.commission.domain;

import com.fasterxml.jackson.databind.JsonNode;
import com.surplusloop.common.exception.ValidationException;

import java.math.BigDecimal;

public interface CommissionStrategy {

    BigDecimal MAX_RATE = new BigDecimal("0.20");
    int MONEY_SCALE = 2;

    CommissionStrategyType type();

    void validateParameters(JsonNode parameters);

    BigDecimal calculate(BigDecimal baseAmountTry, JsonNode parameters);

    static void requirePositiveAmount(BigDecimal baseAmountTry) {
        if (baseAmountTry == null || baseAmountTry.signum() <= 0) {
            throw new ValidationException("Base amount must be greater than zero");
        }
    }

    static BigDecimal requireValidRate(JsonNode node, String fieldName) {
        if (node == null || !node.has(fieldName) || !node.get(fieldName).isNumber()) {
            throw new ValidationException("Parameter '" + fieldName + "' must be a number");
        }
        BigDecimal rate = node.get(fieldName).decimalValue();
        if (rate.signum() < 0 || rate.compareTo(MAX_RATE) > 0) {
            throw new ValidationException("Commission rate must be between 0 and " + MAX_RATE);
        }
        return rate;
    }
}
