package com.surplusloop.contracts.commission;

import java.math.BigDecimal;

public record CommissionResult(BigDecimal amountTry, String strategyType, String parametersJson, String payer) {}
