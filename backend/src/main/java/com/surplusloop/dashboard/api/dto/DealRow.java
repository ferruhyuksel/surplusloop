package com.surplusloop.dashboard.api.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Panodaki "son işlemler" satırı. */
public record DealRow(Long agreementId, Long listingId, String listingTitle, String counterpartyName,
                      BigDecimal quantityTon, BigDecimal totalAmountTry, BigDecimal commissionAmountTry,
                      String status, OffsetDateTime createdAt) {}
