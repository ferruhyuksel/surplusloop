package com.surplusloop.contracts.audit;

public interface AuditService {
    /** actorUserId null => SYSTEM. Çağıranın transaction'ına katılır. */
    void record(EntityType type, Long entityId, String fromStatus, String toStatus, Long actorUserId, String note);
}
