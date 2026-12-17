package com.surplusloop.auth.infrastructure;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** surplusloop.jwt.* — secret en az 32 byte (HS256). */
@Validated
@ConfigurationProperties(prefix = "surplusloop.jwt")
public record JwtProperties(@NotBlank @Size(min = 32) String secret, @Min(1) int expirationHours) {}
