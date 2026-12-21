package com.surplusloop.agreement.api.dto;

import com.surplusloop.agreement.domain.DeliveryMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProposeAgreementRequest(
        @NotNull @DecimalMin(value = "0.01") BigDecimal unitPriceTry,
        @NotNull DeliveryMethod deliveryMethod,
        @Size(max = 250) String deliveryAddress,
        @NotNull LocalDate plannedDeliveryDate,
        @Size(max = 2000) String terms
) {}
