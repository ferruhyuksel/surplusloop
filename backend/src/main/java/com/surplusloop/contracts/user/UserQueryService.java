package com.surplusloop.contracts.user;

public interface UserQueryService {
    UserSummary getSummary(Long userId);  // yoksa NotFoundException
    boolean isActive(Long userId);
}
