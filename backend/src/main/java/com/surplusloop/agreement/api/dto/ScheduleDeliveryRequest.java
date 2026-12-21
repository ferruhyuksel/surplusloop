package com.surplusloop.agreement.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ScheduleDeliveryRequest(
        @NotNull LocalDate scheduledDate,
        @NotBlank @Size(max = 100) String carrierName,
        @NotBlank @Size(max = 15) String vehiclePlate
) {}
