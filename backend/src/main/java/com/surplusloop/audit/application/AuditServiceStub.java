package com.surplusloop.audit.application;

import com.surplusloop.contracts.audit.AuditService;
import com.surplusloop.contracts.audit.EntityType;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

// audit/application/AuditServiceStub.java  (sahibi Ferruh — gerçek gelince sil)
@Service @RequiredArgsConstructor
public class AuditServiceStub implements AuditService {
    private final JdbcTemplate jdbc;

    public void record(EntityType type, Long entityId, String fromStatus, String toStatus, Long actorUserId, String note) {
        jdbc.update("""
            INSERT INTO status_history(entity_type, entity_id, from_status, to_status, actor_user_id, note)
            VALUES (?,?,?,?,?,?)""", type.name(), entityId, fromStatus, toStatus, actorUserId, note);
    }
}
