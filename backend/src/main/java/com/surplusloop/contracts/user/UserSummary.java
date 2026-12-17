package com.surplusloop.contracts.user;

public record UserSummary(Long id, String fullName, String email,
                          Long companyId, String companyName, String city,
                          java.util.Set<Role> roles, boolean active) {}
