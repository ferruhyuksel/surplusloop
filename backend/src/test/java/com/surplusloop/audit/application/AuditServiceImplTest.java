package com.surplusloop.audit.application;

import com.surplusloop.audit.domain.StatusHistory;
import com.surplusloop.audit.infrastructure.StatusHistoryRepository;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.audit.EntityType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;

/** TC-AUD-01..02 */
@ExtendWith(MockitoExtension.class)
class AuditServiceImplTest {

    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");

    @Mock StatusHistoryRepository repository;

    @Test
    void recordsTransitionWithClockTimeAndTruncatedNote() {
        var service = new AuditServiceImpl(repository, Clock.fixed(NOW, ZoneOffset.UTC));

        service.record(EntityType.RESERVATION, 7L, "PENDING", "ACCEPTED", 2L, "x".repeat(600));

        ArgumentCaptor<StatusHistory> saved = ArgumentCaptor.forClass(StatusHistory.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getToStatus()).isEqualTo("ACCEPTED");
        assertThat(saved.getValue().getOccurredAt()).isEqualTo(NOW);
        assertThat(saved.getValue().getNote()).hasSize(500);
    }

    @Test
    void missingToStatusIsRejected() {
        var service = new AuditServiceImpl(repository, Clock.fixed(NOW, ZoneOffset.UTC));

        assertThatThrownBy(() -> service.record(EntityType.LISTING, 1L, "DRAFT", " ", null, null))
                .isInstanceOf(ValidationException.class);
    }
}
