package com.surplusloop.user.application;

import com.surplusloop.common.PageResponse;
import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.events.UserSuspendedEvent;
import com.surplusloop.user.api.dto.AdminUserResponse;
import com.surplusloop.user.domain.User;
import com.surplusloop.user.domain.UserStatus;
import com.surplusloop.user.infrastructure.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Admin kullanıcı yönetimi (FR-ADM-01). */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UserRepository users;
    private final ApplicationEventPublisher events;

    @Transactional(readOnly = true)
    public PageResponse<AdminUserResponse> search(String q, Pageable pageable) {
        String query = q == null ? "" : q.trim(); // null yerine "" — PostgreSQL null parametrenin tipini çözemiyor
        return PageResponse.from(users.search(query, pageable), AdminUserResponse::from);
    }

    @Transactional
    public AdminUserResponse changeStatus(Long adminId, Long targetId, UserStatus newStatus) {
        if (adminId.equals(targetId)) {
            throw new ConflictException("CANNOT_CHANGE_OWN_STATUS", "Admins cannot change their own status");
        }
        User user = users.findWithCompanyById(targetId)
                .orElseThrow(() -> new NotFoundException("User " + targetId + " not found"));
        if (user.getStatus() == newStatus) {
            return AdminUserResponse.from(user);
        }
        if (newStatus == UserStatus.SUSPENDED) {
            user.suspend();
            events.publishEvent(new UserSuspendedEvent(user.getId()));
            log.info("User {} suspended by admin {}", targetId, adminId);
        } else {
            user.activate();
            log.info("User {} activated by admin {}", targetId, adminId);
        }
        return AdminUserResponse.from(user);
    }
}
