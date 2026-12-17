package com.surplusloop.contracts.user;

public interface CurrentUserProvider {
    Long currentUserId();                 // giriş yoksa UnauthorizedException
    java.util.Set<Role> currentRoles();
    boolean hasRole(Role role);
    boolean isAuthenticated();
}
