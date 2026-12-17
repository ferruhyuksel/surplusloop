package com.surplusloop.auth.application;

import com.surplusloop.auth.api.dto.LoginRequest;
import com.surplusloop.auth.api.dto.RegisterRequest;
import com.surplusloop.auth.infrastructure.JwtService;
import com.surplusloop.common.exception.ApiException;
import com.surplusloop.contracts.user.Role;
import com.surplusloop.user.domain.Company;
import com.surplusloop.user.domain.CompanyType;
import com.surplusloop.user.domain.User;
import com.surplusloop.user.infrastructure.CompanyRepository;
import com.surplusloop.user.infrastructure.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** TC-AUTH-04..09 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository users;
    @Mock CompanyRepository companies;
    @Mock JwtService jwtService;

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4); // test için hızlı
    private LoginAttemptService attempts;
    private AuthService service;

    @BeforeEach
    void setUp() {
        attempts = new LoginAttemptService(Clock.systemUTC());
        service = new AuthService(users, companies, encoder, jwtService, attempts);
        lenient().when(jwtService.generate(any(), anyCollection())).thenReturn("jwt-token");
        lenient().when(jwtService.ttl()).thenReturn(Duration.ofHours(8));
    }

    private static RegisterRequest register(String email, String password, Set<Role> roles) {
        return new RegisterRequest(email, password, "Ali Veli", roles,
                new RegisterRequest.CompanyInfo("Veli Yapı", "1234567890", "İzmir", "05320000000", CompanyType.CONTRACTOR));
    }

    private User existingUser(String rawPassword, boolean suspended) {
        User u = new User("ali@x.com", encoder.encode(rawPassword), "Ali", null, Set.of(Role.BUYER));
        if (suspended) u.suspend();
        return u;
    }

    private static HttpStatus statusOf(Throwable t) {
        return ((ApiException) t).getStatus();
    }

    @Test
    void registerCreatesCompanyAndUserAndReturnsToken() {
        when(companies.save(any(Company.class))).thenAnswer(i -> i.getArgument(0));
        when(users.saveAndFlush(any(User.class))).thenAnswer(i -> i.getArgument(0));

        var res = service.register(register("Ali@X.com ", "Gizli123", Set.of(Role.BUYER, Role.SELLER)));

        assertThat(res.token()).isEqualTo("jwt-token");
        assertThat(res.user().email()).isEqualTo("ali@x.com");
        assertThat(res.user().roles()).containsExactly(Role.BUYER, Role.SELLER);
        assertThat(res.user().companyName()).isEqualTo("Veli Yapı");
    }

    @Test
    void registerWithExistingEmailIs409() {
        when(users.existsByEmailIgnoreCase("ali@x.com")).thenReturn(true);

        assertThatThrownBy(() -> service.register(register("ali@x.com", "Gizli123", Set.of(Role.BUYER))))
                .satisfies(e -> assertThat(statusOf(e)).isEqualTo(HttpStatus.CONFLICT))
                .hasFieldOrPropertyWithValue("code", "EMAIL_ALREADY_USED");
        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void registerWithWeakPasswordIs400() {
        assertThatThrownBy(() -> service.register(register("ali@x.com", "sadeceharf", Set.of(Role.BUYER))))
                .satisfies(e -> assertThat(statusOf(e)).isEqualTo(HttpStatus.BAD_REQUEST))
                .hasFieldOrPropertyWithValue("code", "WEAK_PASSWORD");
        assertThatThrownBy(() -> service.register(register("ali@x.com", "12345678", Set.of(Role.BUYER))))
                .hasFieldOrPropertyWithValue("code", "WEAK_PASSWORD");
    }

    @Test
    void registerCannotSelfAssignAdmin() {
        assertThatThrownBy(() -> service.register(register("ali@x.com", "Gizli123", Set.of(Role.ADMIN))))
                .hasFieldOrPropertyWithValue("code", "INVALID_ROLES");
    }

    @Test
    void loginWithCorrectPasswordReturnsToken() {
        when(users.findByEmailIgnoreCase("ali@x.com")).thenReturn(Optional.of(existingUser("Gizli123", false)));

        assertThat(service.login(new LoginRequest("ali@x.com", "Gizli123")).token()).isEqualTo("jwt-token");
    }

    @Test
    void loginWithWrongPasswordOrUnknownEmailIs401WithSameMessage() {
        when(users.findByEmailIgnoreCase("ali@x.com")).thenReturn(Optional.of(existingUser("Gizli123", false)));
        when(users.findByEmailIgnoreCase("yok@x.com")).thenReturn(Optional.empty());

        Throwable wrongPassword = org.assertj.core.api.Assertions.catchThrowable(
                () -> service.login(new LoginRequest("ali@x.com", "Yanlis123")));
        Throwable unknownEmail = org.assertj.core.api.Assertions.catchThrowable(
                () -> service.login(new LoginRequest("yok@x.com", "Yanlis123")));

        assertThat(statusOf(wrongPassword)).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(statusOf(unknownEmail)).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(wrongPassword.getMessage()).isEqualTo(unknownEmail.getMessage());
    }

    @Test
    void suspendedUserLoginIs403() {
        when(users.findByEmailIgnoreCase("ali@x.com")).thenReturn(Optional.of(existingUser("Gizli123", true)));

        assertThatThrownBy(() -> service.login(new LoginRequest("ali@x.com", "Gizli123")))
                .satisfies(e -> assertThat(statusOf(e)).isEqualTo(HttpStatus.FORBIDDEN))
                .hasFieldOrPropertyWithValue("code", "ACCOUNT_SUSPENDED");
    }

    @Test
    void fiveFailedAttemptsLockTheAccountEvenForCorrectPassword() {
        when(users.findByEmailIgnoreCase("ali@x.com")).thenReturn(Optional.of(existingUser("Gizli123", false)));
        for (int i = 0; i < 5; i++) {
            assertThatThrownBy(() -> service.login(new LoginRequest("ali@x.com", "Yanlis123")));
        }

        assertThatThrownBy(() -> service.login(new LoginRequest("ali@x.com", "Gizli123")))
                .satisfies(e -> assertThat(statusOf(e)).isEqualTo(HttpStatus.TOO_MANY_REQUESTS))
                .hasFieldOrPropertyWithValue("code", "TOO_MANY_LOGIN_ATTEMPTS");
    }
}
