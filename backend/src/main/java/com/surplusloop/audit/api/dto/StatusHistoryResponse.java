package com.surplusloop.audit.api.dto;

import java.time.Instant;

public record StatusHistoryResponse(Long id, String fromStatus, String toStatus, Long actorUserId, String actorName,
                                    String note, Instant occurredAt) {}
