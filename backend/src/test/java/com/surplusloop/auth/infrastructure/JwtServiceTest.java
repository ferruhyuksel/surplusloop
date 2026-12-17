package com.surplusloop.auth.infrastructure;

import com.surplusloop.contracts.user.Role;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** TC-AUTH-01..03 */
class JwtServiceTest {

    private static final String SECRET = "test-secret-key-that-is-at-least-32-bytes!";
    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");

    private final JwtService service = new JwtService(new JwtProperties(SECRET, 8), Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void validTokenRoundTripsUserIdAndRoles() {
        String token = service.generate(42L, List.of(Role.SELLER, Role.BUYER));

        var claims = service.parse(token);

        assertThat(claims).isPresent();
        assertThat(claims.get().userId()).isEqualTo(42L);
        assertThat(claims.get().roles()).containsExactlyInAnyOrder(Role.BUYER, Role.SELLER);
    }

    @Test
    void expiredTokenIsRejected() {
        String token = service.generate(42L, List.of(Role.BUYER));
        Clock later = Clock.fixed(NOW.plus(Duration.ofHours(8)).plusSeconds(1), ZoneOffset.UTC);
        JwtService afterExpiry = new JwtService(new JwtProperties(SECRET, 8), later);

        assertThat(afterExpiry.parse(token)).isEmpty();
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        JwtService attacker = new JwtService(
                new JwtProperties("another-secret-key-also-32-bytes-long!!", 8), Clock.fixed(NOW, ZoneOffset.UTC));
        String forged = attacker.generate(1L, List.of(Role.ADMIN));

        assertThat(service.parse(forged)).isEmpty();
    }

    @Test
    void garbageTokenIsRejected() {
        assertThat(service.parse("not-a-jwt")).isEmpty();
        assertThat(service.parse("")).isEmpty();
    }
}
