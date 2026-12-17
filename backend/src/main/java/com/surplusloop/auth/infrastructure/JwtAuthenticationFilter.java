package com.surplusloop.auth.infrastructure;

import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.common.exception.NotFoundException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Chain of Responsibility'nin ikinci halkası: Dev filtresi kimlik koymadıysa Bearer token'ı dener.
 * Geçersiz token veya askıya alınmış kullanıcı → kimlik konmaz → korumalı uçta 401.
 * principal = userId (Long) → CurrentUserProvider dev ve JWT için aynı çalışır.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER = "Bearer ";

    private final JwtService jwtService;
    private final UserQueryService userQueryService;

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String header = req.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith(BEARER)
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            jwtService.parse(header.substring(BEARER.length()).trim())
                    .filter(claims -> isActive(claims.userId()))
                    .ifPresent(claims -> {
                        var authorities = claims.roles().stream()
                                .map(r -> new SimpleGrantedAuthority("ROLE_" + r.name()))
                                .toList();
                        var auth = new UsernamePasswordAuthenticationToken(claims.userId(), null, authorities);
                        SecurityContextHolder.getContext().setAuthentication(auth);
                    });
        }
        chain.doFilter(req, res);
    }

    /** Askıya alınan kullanıcının eski token'ı da hemen geçersiz olur (FR-AUTH-02). */
    private boolean isActive(Long userId) {
        try {
            return userQueryService.isActive(userId);
        } catch (NotFoundException e) {
            return false;
        }
    }
}
