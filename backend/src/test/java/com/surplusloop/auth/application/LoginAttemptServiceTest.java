package com.surplusloop.auth.application;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptServiceTest {

    private final AtomicReference<Instant> now = new AtomicReference<>(Instant.parse("2026-12-20T10:00:00Z"));
    private final Clock clock = new Clock() {
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now.get(); }
    };
    private final LoginAttemptService service = new LoginAttemptService(clock);

    @Test
    void locksAfterFiveFailuresAndUnlocksAfterFiveMinutes() {
        for (int i = 0; i < LoginAttemptService.MAX_ATTEMPTS - 1; i++) {
            service.recordFailure("A@x.com");
        }
        assertThat(service.isLocked("a@x.com")).isFalse();

        service.recordFailure("a@x.com");
        assertThat(service.isLocked("a@x.com")).isTrue();

        now.set(now.get().plus(LoginAttemptService.LOCK_DURATION));
        assertThat(service.isLocked("a@x.com")).isFalse();
    }

    @Test
    void successResetsCounter() {
        for (int i = 0; i < LoginAttemptService.MAX_ATTEMPTS - 1; i++) {
            service.recordFailure("b@x.com");
        }
        service.recordSuccess("b@x.com");
        service.recordFailure("b@x.com");

        assertThat(service.isLocked("b@x.com")).isFalse();
    }
}
