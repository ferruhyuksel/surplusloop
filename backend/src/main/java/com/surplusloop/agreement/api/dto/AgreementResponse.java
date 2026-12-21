package com.surplusloop.agreement.api.dto;

import com.surplusloop.agreement.domain.AgreementAction;
import com.surplusloop.agreement.domain.AgreementStatus;
import com.surplusloop.agreement.domain.DeliveryMethod;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record AgreementResponse(
        Long id,
        Long reservationId,
        Long listingId,
        String listingTitle,
        Long sellerId,
        String sellerName,
        String sellerCompanyName,
        Long buyerId,
        String buyerName,
        String buyerCompanyName,
        BigDecimal quantityTon,
        BigDecimal unitPriceTry,
        BigDecimal totalAmountTry,
        DeliveryMethod deliveryMethod,
        String deliveryAddress,
        LocalDate plannedDeliveryDate,
        String terms,
        AgreementStatus status,
        String commissionStrategy,
        String commissionParamsSnapshot,
        BigDecimal commissionAmountTry,
        String commissionStatus,
        String cancelReason,
        Instant agreedAt,
        Instant completedAt,
        Instant createdAt,
        DeliveryResponse delivery,
        List<AgreementAction> allowedActions
) {}
