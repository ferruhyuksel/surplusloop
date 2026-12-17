package com.surplusloop.user.application;

import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.user.api.dto.ChangePasswordRequest;
import com.surplusloop.user.api.dto.UpdateProfileRequest;
import com.surplusloop.user.api.dto.UserResponse;
import com.surplusloop.user.domain.User;
import com.surplusloop.user.infrastructure.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Giriş yapmış kullanıcının kendi profili (FR-AUTH-03). */
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserResponse getMe(Long userId) {
        return UserResponse.from(load(userId));
    }

    @Transactional
    public UserResponse updateMe(Long userId, UpdateProfileRequest req) {
        User user = load(userId);
        user.rename(req.fullName().trim());
        if (user.getCompany() != null && req.company() != null) {
            var c = req.company();
            user.getCompany().updateDetails(c.name().trim(), c.city().trim(), c.phone().trim(), c.companyType());
        }
        return UserResponse.from(user);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = load(userId);
        if (!passwordEncoder.matches(req.currentPassword(), user.getPasswordHash())) {
            throw new ValidationException("WRONG_CURRENT_PASSWORD", "Current password is incorrect");
        }
        PasswordPolicy.validate(req.newPassword());
        user.changePasswordHash(passwordEncoder.encode(req.newPassword()));
    }

    private User load(Long userId) {
        return users.findWithCompanyById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
    }
}
