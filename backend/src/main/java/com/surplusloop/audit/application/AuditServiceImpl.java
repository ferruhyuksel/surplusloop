package com.surplusloop.audit.application;

import com.surplusloop.audit.domain.StatusHistory;
import com.surplusloop.audit.infrastructure.StatusHistoryRepository;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.audit.AuditService;
import com.surplusloop.contracts.audit.EntityType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

/** contracts.audit.AuditService'in gerçek implementasyonu (AuditServiceStub silindi). */
@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private static final int MAX_NOTE_LENGTH = 500;

    private final StatusHistoryRepository repository;
    private final Clock clock;

    /** Çağıranın transaction'ına katılır: durum değişikliği geri alınırsa kayıt da geri alınır. */
    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void record(EntityType type, Long entityId, String fromStatus, String toStatus, Long actorUserId, String note) {
        if (type == null || entityId == null || toStatus == null || toStatus.isBlank()) {
            throw new ValidationException("type, entityId and toStatus are required");
        }
        String trimmedNote = note == null ? null : note.substring(0, Math.min(note.length(), MAX_NOTE_LENGTH));
        repository.save(new StatusHistory(type, entityId, fromStatus, toStatus, actorUserId, trimmedNote, clock.instant()));
    }
}
