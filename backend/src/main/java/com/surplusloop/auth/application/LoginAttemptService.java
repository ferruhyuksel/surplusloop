package com.surplusloop.auth.application;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Kaba kuvvet koruması: aynı e-posta için 5 başarısız denemede 5 dk kilit (in-memory).
 * Tek instance için yeterli; çok instance'ta Redis vb. gerekir (design doc — sınırlamalar).
 */
@Service
public class LoginAttemptService {

    static final int MAX_ATTEMPTS = 5;
    static final Duration LOCK_DURATION = Duration.ofMinutes(5);

    private record Attempts(int failures, Instant lockedUntil) {}

    private final Map<String, Attempts> attempts = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    public boolean isLocked(String email) {
        Attempts a = attempts.get(key(email));
        return a != null && a.lockedUntil() != null && clock.instant().isBefore(a.lockedUntil());
    }

    public void recordFailure(String email) {
        attempts.compute(key(email), (k, a) -> {
            Instant now = clock.instant();
            // kilit süresi dolduysa sayaç sıfırdan başlar
            int failures = (a == null || (a.lockedUntil() != null && !now.isBefore(a.lockedUntil()))) ? 1 : a.failures() + 1;
            return new Attempts(failures, failures >= MAX_ATTEMPTS ? now.plus(LOCK_DURATION) : null);
        });
    }

    public void recordSuccess(String email) {
        attempts.remove(key(email));
    }

    private static String key(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
