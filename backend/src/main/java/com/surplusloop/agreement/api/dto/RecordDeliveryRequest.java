package com.surplusloop.agreement.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RecordDeliveryRequest(
        @NotNull @DecimalMin(value = "0.001") BigDecimal deliveredQuantityTon,
        @NotBlank @Size(max = 100) String receiverName,
        @NotNull Long proofFileId,
        @Size(max = 500) String notes
) {}
