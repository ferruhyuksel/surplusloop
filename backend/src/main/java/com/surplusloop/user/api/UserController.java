package com.surplusloop.user.api;

import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.user.api.dto.ChangePasswordRequest;
import com.surplusloop.user.api.dto.UpdateProfileRequest;
import com.surplusloop.user.api.dto.UserResponse;
import com.surplusloop.user.application.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/me")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class UserController {

    private final UserService userService;
    private final CurrentUserProvider currentUser;

    @GetMapping
    public UserResponse me() {
        return userService.getMe(currentUser.currentUserId());
    }

    @PutMapping
    public UserResponse updateMe(@Valid @RequestBody UpdateProfileRequest req) {
        return userService.updateMe(currentUser.currentUserId(), req);
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        userService.changePassword(currentUser.currentUserId(), req);
        return ResponseEntity.noContent().build();
    }
}
