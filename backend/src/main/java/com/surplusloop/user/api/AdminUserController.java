package com.surplusloop.user.api;

import com.surplusloop.common.PageResponse;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.user.api.dto.AdminUserResponse;
import com.surplusloop.user.api.dto.UpdateUserStatusRequest;
import com.surplusloop.user.application.AdminUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private static final int MAX_PAGE_SIZE = 100;

    private final AdminUserService adminUserService;
    private final CurrentUserProvider currentUser;

    @GetMapping
    public PageResponse<AdminUserResponse> search(@RequestParam(required = false) String q,
                                                  @RequestParam(defaultValue = "0") @Min(0) int page,
                                                  @RequestParam(defaultValue = "20") @Min(1) @Max(MAX_PAGE_SIZE) int size) {
        return adminUserService.search(q, PageRequest.of(page, size, Sort.by("id")));
    }

    @PatchMapping("/{id}/status")
    public AdminUserResponse changeStatus(@PathVariable Long id, @Valid @RequestBody UpdateUserStatusRequest req) {
        return adminUserService.changeStatus(currentUser.currentUserId(), id, req.status());
    }
}
