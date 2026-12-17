package com.surplusloop.audit.api;

import com.surplusloop.audit.api.dto.StatusHistoryResponse;
import com.surplusloop.audit.application.AuditQueryService;
import com.surplusloop.contracts.audit.EntityType;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class AuditController {

    private final AuditQueryService auditQueryService;

    /** Örn: GET /api/audit/AGREEMENT/3001 — taraflar ve ADMIN. */
    @GetMapping("/{entityType}/{entityId}")
    public List<StatusHistoryResponse> history(@PathVariable EntityType entityType, @PathVariable Long entityId) {
        return auditQueryService.history(entityType, entityId);
    }
}
