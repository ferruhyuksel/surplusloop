package com.surplusloop.auth.infrastructure;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Geliştirici kimlik doğrulaması (Ek C.3): X-Dev-User-Id (+ X-Dev-Roles) header'ı ile giriş.
 * Sadece dev ve test profillerinde bean olarak vardır — PROD'DA YOK.
 */
@Component
@Profile({"dev", "test"})          // PROD'DA YOK
public class DevHeaderAuthenticationFilter extends OncePerRequestFilter {

    public static final String USER_HEADER = "X-Dev-User-Id";
    public static final String ROLES_HEADER = "X-Dev-Roles";

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String userId = req.getHeader(USER_HEADER);
        if (userId != null && userId.matches("\\d{1,18}")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String roles = Optional.ofNullable(req.getHeader(ROLES_HEADER)).orElse("BUYER");
            List<SimpleGrantedAuthority> auths = Arrays.stream(roles.split(","))
                    .map(String::trim)
                    .filter(r -> !r.isEmpty())
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                    .toList();
            var auth = new UsernamePasswordAuthenticationToken(Long.valueOf(userId), null, auths);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        chain.doFilter(req, res);
    }
}
