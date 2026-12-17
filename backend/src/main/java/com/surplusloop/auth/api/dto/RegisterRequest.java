package com.surplusloop.auth.api.dto;

import com.surplusloop.contracts.user.Role;
import com.surplusloop.user.domain.CompanyType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record RegisterRequest(
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotBlank @Size(max = 100) String fullName,
        @NotEmpty Set<Role> roles,
        @NotNull @Valid CompanyInfo company) {

    public record CompanyInfo(
            @NotBlank @Size(max = 150) String name,
            @NotBlank @Pattern(regexp = "^\\d{10}$", message = "must be exactly 10 digits") String taxNumber,
            @NotBlank @Size(max = 50) String city,
            @NotBlank @Pattern(regexp = "^\\+?[0-9 ]{10,20}$", message = "must be a valid phone number") String phone,
            @NotNull CompanyType companyType) {}
}
