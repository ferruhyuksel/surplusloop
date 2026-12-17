package com.surplusloop.audit.application;

import com.surplusloop.audit.api.dto.StatusHistoryResponse;
import com.surplusloop.audit.infrastructure.StatusHistoryRepository;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.audit.EntityType;
import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.contracts.user.Role;
import com.surplusloop.contracts.user.UserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuditQueryService {

    static final String SYSTEM_ACTOR = "Sistem";

    private final StatusHistoryRepository repository;
    private final AuditAccessPolicy accessPolicy;
    private final CurrentUserProvider currentUser;
    private final UserQueryService userQuery;

    @Transactional(readOnly = true)
    public List<StatusHistoryResponse> history(EntityType type, Long entityId) {
        Long me = currentUser.currentUserId();
        if (!currentUser.hasRole(Role.ADMIN) && !accessPolicy.isParty(type, entityId, me)) {
            throw new ForbiddenException("You are not a party of this " + type.name().toLowerCase());
        }
        Map<Long, String> names = new HashMap<>();
        return repository.findByEntityTypeAndEntityIdOrderByOccurredAtAscIdAsc(type, entityId).stream()
                .map(h -> new StatusHistoryResponse(h.getId(), h.getFromStatus(), h.getToStatus(), h.getActorUserId(),
                        h.getActorUserId() == null ? SYSTEM_ACTOR : names.computeIfAbsent(h.getActorUserId(), this::nameOf),
                        h.getNote(), h.getOccurredAt()))
                .toList();
    }

    private String nameOf(Long userId) {
        try {
            return userQuery.getSummary(userId).fullName();
        } catch (NotFoundException e) {
            return "#" + userId;
        }
    }
}
