package com.surplusloop.agreement.domain;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AgreementTransitionPolicyTest {

    private final AgreementTransitionPolicy policy = new AgreementTransitionPolicy();

    private SaleAgreement sampleAgreement() {
        return SaleAgreement.propose(
                1L, 10L, 100L, 200L,
                new BigDecimal("4.000"), new BigDecimal("21000.00"), new BigDecimal("84000.00"),
                DeliveryMethod.BUYER_PICKUP, null, LocalDate.now().plusDays(2), "Terms",
                "PERCENTAGE", "{\"rate\":0.03}", new BigDecimal("2520.00")
        );
    }

    @Test
    void enforcesRoleAndStateAcrossLifecycle() {
        SaleAgreement agreement = sampleAgreement();

        assertThat(policy.allowedActions(agreement, 200L))
                .containsExactlyInAnyOrder(AgreementAction.CONFIRM, AgreementAction.CANCEL);
        assertThat(policy.allowedActions(agreement, 100L))
                .containsExactly(AgreementAction.CANCEL);

        assertThatThrownBy(() -> policy.validate(agreement, AgreementAction.CONFIRM, 100L))
                .isInstanceOf(ForbiddenException.class);
        assertThat(policy.validate(agreement, AgreementAction.CONFIRM, 200L))
                .isEqualTo(AgreementStatus.AGREED);

        agreement.markAgreed("PERCENTAGE", "{\"rate\":0.03}", new BigDecimal("2520.00"), Instant.now());
        assertThat(policy.validate(agreement, AgreementAction.SCHEDULE_DELIVERY, 100L))
                .isEqualTo(AgreementStatus.DELIVERY_SCHEDULED);

        agreement.markDeliveryScheduled();
        assertThat(policy.validate(agreement, AgreementAction.RECORD_DELIVERY, 100L))
                .isEqualTo(AgreementStatus.DELIVERED);

        agreement.markDelivered();
        assertThatThrownBy(() -> policy.validate(agreement, AgreementAction.CANCEL, 200L))
                .isInstanceOf(ConflictException.class);
        assertThat(policy.validate(agreement, AgreementAction.COMPLETE, 200L))
                .isEqualTo(AgreementStatus.COMPLETED);
    }

    @Test
    void rejectsOutsiderForAllActions() {
        SaleAgreement agreement = sampleAgreement();
        assertThat(policy.allowedActions(agreement, 999L)).isEmpty();
        assertThatThrownBy(() -> policy.validate(agreement, AgreementAction.CANCEL, 999L))
                .isInstanceOf(ForbiddenException.class);
    }
}
