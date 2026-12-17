package com.surplusloop.auth.application;

import com.surplusloop.contracts.user.Role;
import com.surplusloop.support.AbstractIntegrationTest;
import com.surplusloop.user.domain.Company;
import com.surplusloop.user.domain.CompanyType;
import com.surplusloop.user.domain.User;
import com.surplusloop.user.infrastructure.CompanyRepository;
import com.surplusloop.user.infrastructure.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.jdbc.Sql;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * TC-AUTH-20 — AuthService'in 409'a çevirdiği kısıt adları gerçek PostgreSQL'deki adlarla aynı mı?
 * (Adlar yanlış olursa eşzamanlı kayıt 409 yerine 500 döner; Mockito testleri bunu yakalayamaz.)
 */
@Sql("/sql/ferruh/users-fixture.sql")
class RegisterConstraintNamesIT extends AbstractIntegrationTest {

    @Autowired UserRepository users;
    @Autowired CompanyRepository companies;

    @Test
    void uniqueConstraintNamesMatchPostgres() {
        // fixture: companies.tax_number '1000000101', users.email 'buyer102@test.local'
        assertThatThrownBy(() -> companies.saveAndFlush(
                new Company("Kopya", "1000000101", "İzmir", "02320000000", CompanyType.CONTRACTOR)))
                .isInstanceOf(DataIntegrityViolationException.class)
                .satisfies(e -> assertThat(AuthService.isViolationOf(e, AuthService.TAX_NUMBER_CONSTRAINT)).isTrue());

        assertThatThrownBy(() -> users.saveAndFlush(
                new User("buyer102@test.local", "x", "Kopya", null, Set.of(Role.BUYER))))
                .isInstanceOf(DataIntegrityViolationException.class)
                .satisfies(e -> assertThat(AuthService.isViolationOf(e, AuthService.EMAIL_CONSTRAINT)).isTrue());
    }
}
