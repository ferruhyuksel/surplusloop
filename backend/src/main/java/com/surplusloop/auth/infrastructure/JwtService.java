package com.surplusloop.auth.infrastructure;

import com.surplusloop.contracts.user.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** HS256 imzalı JWT üretir ve doğrular. subject = userId, "roles" claim'i = rol listesi. */
@Service
public class JwtService {

    private static final String ROLES_CLAIM = "roles";
    private static final String ISSUER = "surplusloop";

    private final SecretKey key;
    private final Duration ttl;
    private final Clock clock;

    public JwtService(JwtProperties props, Clock clock) {
        this.key = Keys.hmacShaKeyFor(props.secret().getBytes(StandardCharsets.UTF_8));
        this.ttl = Duration.ofHours(props.expirationHours());
        this.clock = clock;
    }

    public record TokenClaims(Long userId, Set<Role> roles) {}

    public String generate(Long userId, Collection<Role> roles) {
        Instant now = clock.instant();
        return Jwts.builder()
                .issuer(ISSUER)
                .subject(String.valueOf(userId))
                .claim(ROLES_CLAIM, roles.stream().map(Enum::name).sorted().toList())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    /** Geçerli değilse (imza, süre, format) boş döner — hatayı çağıran 401'e çevirir. */
    public Optional<TokenClaims> parse(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .requireIssuer(ISSUER)
                    .clock(() -> Date.from(clock.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Long userId = Long.valueOf(claims.getSubject());
            return Optional.of(new TokenClaims(userId, readRoles(claims.get(ROLES_CLAIM))));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    public Duration ttl() {
        return ttl;
    }

    private static Set<Role> readRoles(Object raw) {
        if (!(raw instanceof List<?> list)) {
            return Set.of();
        }
        Set<String> valid = Arrays.stream(Role.values()).map(Enum::name).collect(Collectors.toSet());
        return list.stream().map(String::valueOf).filter(valid::contains).map(Role::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Role.class)));
    }
}
