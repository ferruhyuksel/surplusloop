package com.surplusloop.auth.api.dto;

import com.surplusloop.user.api.dto.UserResponse;

public record AuthResponse(String token, long expiresInSeconds, UserResponse user) {}
