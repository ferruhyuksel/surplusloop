package com.surplusloop.commission.application;

import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.commission.CommissionCalculator;
import com.surplusloop.contracts.commission.CommissionResult;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

// commission/application/CommissionCalculatorStub.java  (sahibi Furkan — gerçek gelince sil)
// Stub: sabit %3, PERCENTAGE, SELLER.
@Service
public class CommissionCalculatorStub implements CommissionCalculator {
    private static final BigDecimal RATE = new BigDecimal("0.03");

    public CommissionResult calculate(BigDecimal baseAmountTry) {
        if (baseAmountTry == null || baseAmountTry.signum() <= 0) throw new ValidationException("Amount must be positive");
        BigDecimal amount = baseAmountTry.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
        return new CommissionResult(amount, "PERCENTAGE", "{\"rate\":0.03}", "SELLER");
    }
}
