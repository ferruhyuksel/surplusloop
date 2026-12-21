package com.surplusloop.agreement.api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record DeliveryResponse(
        Long id,
        LocalDate scheduledDate,
        String carrierName,
        String vehiclePlate,
        Instant deliveredAt,
        BigDecimal deliveredQuantityTon,
        Long proofFileId,
        String proofFileUrl,
        String receiverName,
        String notes
) {}
