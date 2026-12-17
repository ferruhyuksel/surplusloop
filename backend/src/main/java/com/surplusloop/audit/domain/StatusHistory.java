package com.surplusloop.audit.domain;

import com.surplusloop.contracts.audit.EntityType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.time.Instant;

/**
 * Değiştirilemez durum geçmişi kaydı (FR-AUD-01, NFR-DATA-02).
 * @Immutable → Hibernate UPDATE üretmez; DB'de ayrıca UPDATE/DELETE trigger'ı var (V1_01).
 */
@Entity
@Immutable
@Table(name = "status_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false, length = 30, updatable = false)
    private EntityType entityType;

    @Column(name = "entity_id", nullable = false, updatable = false)
    private Long entityId;

    @Column(name = "from_status", length = 30, updatable = false)
    private String fromStatus;

    @Column(name = "to_status", nullable = false, length = 30, updatable = false)
    private String toStatus;

    /** null = SYSTEM */
    @Column(name = "actor_user_id", updatable = false)
    private Long actorUserId;

    @Column(length = 500, updatable = false)
    private String note;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    public StatusHistory(EntityType entityType, Long entityId, String fromStatus, String toStatus,
                         Long actorUserId, String note, Instant occurredAt) {
        this.entityType = entityType;
        this.entityId = entityId;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.actorUserId = actorUserId;
        this.note = note;
        this.occurredAt = occurredAt;
    }
}
