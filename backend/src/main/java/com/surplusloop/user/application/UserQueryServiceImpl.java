package com.surplusloop.user.application;

import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.contracts.user.UserSummary;
import com.surplusloop.user.domain.Company;
import com.surplusloop.user.domain.User;
import com.surplusloop.user.infrastructure.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/** contracts.user.UserQueryService'in gerçek implementasyonu (UserQueryServiceStub silindi). */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserQueryServiceImpl implements UserQueryService {

    private final UserRepository users;

    @Override
    public UserSummary getSummary(Long userId) {
        User u = users.findWithCompanyById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
        return toSummary(u);
    }

    @Override
    public boolean isActive(Long userId) {
        return users.findById(userId).map(User::isActive)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
    }

    static UserSummary toSummary(User u) {
        Company c = u.getCompany();
        return new UserSummary(u.getId(), u.getFullName(), u.getEmail(),
                c == null ? null : c.getId(),
                c == null ? null : c.getName(),
                c == null ? null : c.getCity(),
                Set.copyOf(u.getRoles()), u.isActive());
    }
}
