package com.surplusloop.auth.application;

import com.surplusloop.auth.api.dto.AuthResponse;
import com.surplusloop.auth.api.dto.LoginRequest;
import com.surplusloop.auth.api.dto.RegisterRequest;
import com.surplusloop.auth.infrastructure.JwtService;
import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import com.surplusloop.common.exception.TooManyRequestsException;
import com.surplusloop.common.exception.UnauthorizedException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.user.Role;
import com.surplusloop.user.api.dto.UserResponse;
import com.surplusloop.user.application.PasswordPolicy;
import com.surplusloop.user.domain.Company;
import com.surplusloop.user.domain.User;
import com.surplusloop.user.infrastructure.CompanyRepository;
import com.surplusloop.user.infrastructure.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

/** Kayıt ve giriş (FR-AUTH-01, FR-AUTH-02). */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Set<Role> SELF_ASSIGNABLE = EnumSet.of(Role.BUYER, Role.SELLER);
    /** Kullanıcı yoksa da BCrypt çalışsın diye (zamanlama farkıyla e-posta tahmini engellenir). */
    /** PostgreSQL'in V1_01'deki satır içi UNIQUE kısıtlarına verdiği varsayılan adlar. */
    static final String EMAIL_CONSTRAINT = "users_email_key";
    static final String TAX_NUMBER_CONSTRAINT = "companies_tax_number_key";
    private static final String DUMMY_HASH = "$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe";

    private final UserRepository users;
    private final CompanyRepository companies;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginAttemptService loginAttempts;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = normalizeEmail(req.email());
        PasswordPolicy.validate(req.password());
        if (req.roles() == null || req.roles().isEmpty() || !SELF_ASSIGNABLE.containsAll(req.roles())) {
            throw new ValidationException("INVALID_ROLES", "Roles must be BUYER and/or SELLER");
        }
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("EMAIL_ALREADY_USED", "This e-mail is already registered");
        }
        var c = req.company();
        if (companies.existsByTaxNumber(c.taxNumber())) {
            throw new ConflictException("TAX_NUMBER_ALREADY_USED", "A company with this tax number is already registered");
        }
        try {
            Company company = companies.save(new Company(c.name().trim(), c.taxNumber(), c.city().trim(),
                    c.phone().trim(), c.companyType()));
            User user = users.saveAndFlush(new User(email, passwordEncoder.encode(req.password()),
                    req.fullName().trim(), company, EnumSet.copyOf(req.roles())));
            return issue(user);
        } catch (DataIntegrityViolationException e) {
            // Aynı anda iki kayıt: yukarıdaki exists kontrollerini ikisi de geçerse UNIQUE kısıt son savunmadır.
            // Yalnızca bu iki kısıt 409'a çevrilir; diğer ihlaller gizlenmez (log + 500).
            if (isViolationOf(e, EMAIL_CONSTRAINT)) {
                throw new ConflictException("EMAIL_ALREADY_USED", "This e-mail is already registered");
            }
            if (isViolationOf(e, TAX_NUMBER_CONSTRAINT)) {
                throw new ConflictException("TAX_NUMBER_ALREADY_USED", "A company with this tax number is already registered");
            }
            log.error("Unexpected integrity violation during registration", e);
            throw e;
        }
    }

    static boolean isViolationOf(Throwable ex, String constraintName) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof org.hibernate.exception.ConstraintViolationException cve
                    && constraintName.equalsIgnoreCase(cve.getConstraintName())) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        String email = normalizeEmail(req.email());
        if (loginAttempts.isLocked(email)) {
            throw new TooManyRequestsException("TOO_MANY_LOGIN_ATTEMPTS",
                    "Too many failed attempts. Please try again in a few minutes.");
        }
        User user = users.findByEmailIgnoreCase(email).orElse(null);
        String hash = user == null ? DUMMY_HASH : user.getPasswordHash();
        boolean passwordOk = passwordEncoder.matches(req.password(), hash);
        if (user == null || !passwordOk) {
            loginAttempts.recordFailure(email);
            // hangi alanın yanlış olduğu söylenmez
            throw new UnauthorizedException("INVALID_CREDENTIALS", "E-mail or password is incorrect");
        }
        if (!user.isActive()) {
            throw new ForbiddenException("ACCOUNT_SUSPENDED", "Your account has been suspended");
        }
        loginAttempts.recordSuccess(email);
        return issue(user);
    }

    private AuthResponse issue(User user) {
        String token = jwtService.generate(user.getId(), user.getRoles());
        return new AuthResponse(token, jwtService.ttl().toSeconds(), UserResponse.from(user));
    }

    private static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }
}
