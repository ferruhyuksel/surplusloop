package com.surplusloop.dashboard.domain.report;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record TransactionRow(Long agreementId, OffsetDateTime createdAt, String sellerName, String buyerName,
                             String listingTitle, BigDecimal quantityTon, BigDecimal unitPriceTry,
                             BigDecimal totalAmountTry, BigDecimal commissionAmountTry,
                             String commissionStatus, String status) {}
