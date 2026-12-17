package com.surplusloop.contracts.commission;

import java.math.BigDecimal;

public interface CommissionCalculator {
    CommissionResult calculate(BigDecimal baseAmountTry);   // <= 0 ise ValidationException
}
