package com.surplusloop.audit.infrastructure;

import com.surplusloop.audit.domain.StatusHistory;
import com.surplusloop.contracts.audit.EntityType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    List<StatusHistory> findByEntityTypeAndEntityIdOrderByOccurredAtAscIdAsc(EntityType entityType, Long entityId);
}
