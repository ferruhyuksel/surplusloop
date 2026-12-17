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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

/** Kayıt ve giriş (FR-AUTH-01, FR-AUTH-02). */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Set<Role> SELF_ASSIGNABLE = EnumSet.of(Role.BUYER, Role.SELLER);
    /** Kullanıcı yoksa da BCrypt çalışsın diye (zamanlama farkıyla e-posta tahmini engellenir). */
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
            // aynı anda iki kayıt: unique index son savunma
            throw new ConflictException("EMAIL_ALREADY_USED", "This e-mail or tax number is already registered");
        }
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
