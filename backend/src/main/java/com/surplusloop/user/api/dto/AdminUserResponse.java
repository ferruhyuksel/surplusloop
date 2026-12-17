package com.surplusloop.user.api.dto;

import com.surplusloop.contracts.user.Role;
import com.surplusloop.user.domain.User;
import com.surplusloop.user.domain.UserStatus;

import java.time.Instant;
import java.util.List;

public record AdminUserResponse(Long id, String fullName, String email, String companyName, String city,
                                List<Role> roles, UserStatus status, Instant createdAt) {
    public static AdminUserResponse from(User u) {
        return new AdminUserResponse(u.getId(), u.getFullName(), u.getEmail(),
                u.getCompany() == null ? null : u.getCompany().getName(),
                u.getCompany() == null ? null : u.getCompany().getCity(),
                u.getRoles().stream().sorted().toList(), u.getStatus(), u.getCreatedAt());
    }
}
