package com.surplusloop.user.application;

import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.user.Role;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.contracts.user.UserSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.EnumSet;
import java.util.Set;

// user/application/UserQueryServiceStub.java  (sahibi Ferruh — gerçek gelince sil)
@Service @RequiredArgsConstructor
public class UserQueryServiceStub implements UserQueryService {
    private final JdbcTemplate jdbc;

    public UserSummary getSummary(Long userId) {
        try {
            UserSummary base = jdbc.queryForObject("""
                SELECT u.id, u.full_name, u.email, u.company_id, u.status, c.name AS company_name, c.city
                FROM users u LEFT JOIN companies c ON c.id = u.company_id WHERE u.id = ?""",
                (rs, i) -> new UserSummary(rs.getLong("id"), rs.getString("full_name"), rs.getString("email"),
                    (Long) rs.getObject("company_id"), rs.getString("company_name"), rs.getString("city"),
                    Set.of(), "ACTIVE".equals(rs.getString("status"))),
                userId);
            Set<Role> roles = EnumSet.noneOf(Role.class);
            jdbc.queryForList("SELECT role FROM user_roles WHERE user_id = ?", String.class, userId)
                .forEach(r -> roles.add(Role.valueOf(r)));
            return new UserSummary(base.id(), base.fullName(), base.email(), base.companyId(),
                base.companyName(), base.city(), roles, base.active());
        } catch (EmptyResultDataAccessException e) { throw new NotFoundException("User " + userId + " not found"); }
    }

    public boolean isActive(Long userId) {
        return getSummary(userId).active();
    }
}
