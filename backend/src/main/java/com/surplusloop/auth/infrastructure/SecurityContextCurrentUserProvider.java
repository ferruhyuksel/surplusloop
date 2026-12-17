package com.surplusloop.auth.infrastructure;

import com.surplusloop.common.exception.UnauthorizedException;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.contracts.user.Role;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * CurrentUserProvider'ın tek implementasyonu. Hem DevHeader hem JWT filtresi principal olarak
 * userId (Long) koyar → iki kimlik yöntemi de burada aynı şekilde çalışır (Ek C.3).
 */
@Component
public class SecurityContextCurrentUserProvider implements CurrentUserProvider {

    private static final String ROLE_PREFIX = "ROLE_";

    @Override
    public Long currentUserId() {
        Authentication auth = authentication();
        if (auth == null || !(auth.getPrincipal() instanceof Long id)) {
            throw new UnauthorizedException("Authentication required");
        }
        return id;
    }

    @Override
    public Set<Role> currentRoles() {
        Authentication auth = authentication();
        if (auth == null) {
            return Set.of();
        }
        Set<String> names = Arrays.stream(Role.values()).map(Enum::name).collect(Collectors.toSet());
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith(ROLE_PREFIX))
                .map(a -> a.substring(ROLE_PREFIX.length()))
                .filter(names::contains)
                .map(Role::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Role.class)));
    }

    @Override
    public boolean hasRole(Role role) {
        return currentRoles().contains(role);
    }

    @Override
    public boolean isAuthenticated() {
        Authentication auth = authentication();
        return auth != null && auth.getPrincipal() instanceof Long;
    }

    private Authentication authentication() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth instanceof AnonymousAuthenticationToken || !auth.isAuthenticated()) {
            return null;
        }
        return auth;
    }
}
