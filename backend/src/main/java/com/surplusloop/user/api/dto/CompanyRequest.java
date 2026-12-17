package com.surplusloop.user.api.dto;

import com.surplusloop.user.domain.CompanyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Profil güncellemede şirket bilgileri (vergi no değiştirilemez). */
public record CompanyRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 50) String city,
        @NotBlank @Pattern(regexp = "^\\+?[0-9 ]{10,20}$", message = "must be a valid phone number") String phone,
        @NotNull CompanyType companyType) {}
