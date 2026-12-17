package com.surplusloop.user.api.dto;

import com.surplusloop.contracts.user.Role;
import com.surplusloop.user.domain.User;
import com.surplusloop.user.domain.UserStatus;

import java.util.List;

/** Frontend'deki CurrentUser (Ek E.1) ile uyumlu: id, fullName, email, companyName, roles (+ ek alanlar). */
public record UserResponse(Long id, String fullName, String email, String companyName, List<Role> roles,
                           UserStatus status, CompanyResponse company) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getFullName(), u.getEmail(),
                u.getCompany() == null ? null : u.getCompany().getName(),
                u.getRoles().stream().sorted().toList(), u.getStatus(), CompanyResponse.from(u.getCompany()));
    }
}
