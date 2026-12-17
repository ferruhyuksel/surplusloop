package com.surplusloop.reservation.application;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * {@code surplusloop.reservation.*} yapılandırması (application.yml).
 */
@Validated
@ConfigurationProperties(prefix = "surplusloop.reservation")
public record ReservationProperties(
        @Min(1) long pendingTtlHours,
        @Min(1) long acceptedTtlHours,
        @Min(1000) long expiryCheckMs
) {
    public Duration pendingTtl() {
        return Duration.ofHours(pendingTtlHours);
    }

    public Duration acceptedTtl() {
        return Duration.ofHours(acceptedTtlHours);
    }
}
