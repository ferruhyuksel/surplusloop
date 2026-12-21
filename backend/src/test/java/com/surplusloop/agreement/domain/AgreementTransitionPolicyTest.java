package com.surplusloop.agreement.domain;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AgreementTransitionPolicyTest {

    private static final long SELLER_ID = 100L;
    private static final long BUYER_ID = 200L;
    private static final long OUTSIDER_ID = 999L;

    private final AgreementTransitionPolicy policy = new AgreementTransitionPolicy();

    private SaleAgreement agreementInStatus(AgreementStatus status) {
        SaleAgreement agreement = SaleAgreement.propose(
                1L, 10L, SELLER_ID, BUYER_ID,
                new BigDecimal("4.000"), new BigDecimal("21000.00"), new BigDecimal("84000.00"),
                DeliveryMethod.BUYER_PICKUP, null, LocalDate.now().plusDays(2), "Terms",
                "PERCENTAGE", "{\"rate\":0.03}", new BigDecimal("2520.00")
        );
        if (status == AgreementStatus.PROPOSED) return agreement;
        if (status == AgreementStatus.CANCELLED) {
            agreement.markCancelled("Iptal");
            return agreement;
        }
        agreement.markAgreed("PERCENTAGE", "{\"rate\":0.03}", new BigDecimal("2520.00"), Instant.now());
        if (status == AgreementStatus.AGREED) return agreement;
        agreement.markDeliveryScheduled();
        if (status == AgreementStatus.DELIVERY_SCHEDULED) return agreement;
        agreement.markDelivered();
        if (status == AgreementStatus.DELIVERED) return agreement;
        agreement.markCompleted(Instant.now());
        return agreement;
    }

    static Stream<Arguments> validTransitions() {
        return Stream.of(
                Arguments.of(AgreementStatus.PROPOSED, AgreementAction.CONFIRM, BUYER_ID, AgreementStatus.AGREED),
                Arguments.of(AgreementStatus.PROPOSED, AgreementAction.CANCEL, SELLER_ID, AgreementStatus.CANCELLED),
                Arguments.of(AgreementStatus.PROPOSED, AgreementAction.CANCEL, BUYER_ID, AgreementStatus.CANCELLED),
                Arguments.of(AgreementStatus.AGREED, AgreementAction.SCHEDULE_DELIVERY, SELLER_ID, AgreementStatus.DELIVERY_SCHEDULED),
                Arguments.of(AgreementStatus.AGREED, AgreementAction.CANCEL, SELLER_ID, AgreementStatus.CANCELLED),
                Arguments.of(AgreementStatus.AGREED, AgreementAction.CANCEL, BUYER_ID, AgreementStatus.CANCELLED),
                Arguments.of(AgreementStatus.DELIVERY_SCHEDULED, AgreementAction.RECORD_DELIVERY, SELLER_ID, AgreementStatus.DELIVERED),
                Arguments.of(AgreementStatus.DELIVERY_SCHEDULED, AgreementAction.CANCEL, SELLER_ID, AgreementStatus.CANCELLED),
                Arguments.of(AgreementStatus.DELIVERY_SCHEDULED, AgreementAction.CANCEL, BUYER_ID, AgreementStatus.CANCELLED),
                Arguments.of(AgreementStatus.DELIVERED, AgreementAction.COMPLETE, BUYER_ID, AgreementStatus.COMPLETED)
        );
    }

    @ParameterizedTest
    @MethodSource("validTransitions")
    void allowsValidTransitionForAuthorizedRole(AgreementStatus from, AgreementAction action, long actorId, AgreementStatus expected) {
        SaleAgreement agreement = agreementInStatus(from);
        assertThat(policy.validate(agreement, action, actorId)).isEqualTo(expected);
        assertThat(policy.allowedActions(agreement, actorId)).contains(action);
    }

    static Stream<Arguments> wrongRoleTransitions() {
        return Stream.of(
                Arguments.of(AgreementStatus.PROPOSED, AgreementAction.CONFIRM, SELLER_ID),
                Arguments.of(AgreementStatus.AGREED, AgreementAction.SCHEDULE_DELIVERY, BUYER_ID),
                Arguments.of(AgreementStatus.DELIVERY_SCHEDULED, AgreementAction.RECORD_DELIVERY, BUYER_ID),
                Arguments.of(AgreementStatus.DELIVERED, AgreementAction.COMPLETE, SELLER_ID)
        );
    }

    @ParameterizedTest
    @MethodSource("wrongRoleTransitions")
    void rejectsWrongRoleWithForbidden(AgreementStatus from, AgreementAction action, long wrongActorId) {
        SaleAgreement agreement = agreementInStatus(from);
        assertThatThrownBy(() -> policy.validate(agreement, action, wrongActorId))
                .isInstanceOf(ForbiddenException.class);
        assertThat(policy.allowedActions(agreement, wrongActorId)).doesNotContain(action);
    }

    static Stream<Arguments> invalidStateTransitions() {
        return Stream.of(
                Arguments.of(AgreementStatus.PROPOSED, AgreementAction.SCHEDULE_DELIVERY, SELLER_ID),
                Arguments.of(AgreementStatus.PROPOSED, AgreementAction.RECORD_DELIVERY, SELLER_ID),
                Arguments.of(AgreementStatus.PROPOSED, AgreementAction.COMPLETE, BUYER_ID),
                Arguments.of(AgreementStatus.AGREED, AgreementAction.CONFIRM, BUYER_ID),
                Arguments.of(AgreementStatus.AGREED, AgreementAction.RECORD_DELIVERY, SELLER_ID),
                Arguments.of(AgreementStatus.DELIVERY_SCHEDULED, AgreementAction.COMPLETE, BUYER_ID),
                Arguments.of(AgreementStatus.DELIVERED, AgreementAction.CANCEL, BUYER_ID),
                Arguments.of(AgreementStatus.DELIVERED, AgreementAction.CANCEL, SELLER_ID),
                Arguments.of(AgreementStatus.COMPLETED, AgreementAction.CANCEL, BUYER_ID),
                Arguments.of(AgreementStatus.CANCELLED, AgreementAction.CONFIRM, BUYER_ID)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidStateTransitions")
    void rejectsInvalidStateTransitionWithConflict(AgreementStatus from, AgreementAction action, long actorId) {
        SaleAgreement agreement = agreementInStatus(from);
        assertThatThrownBy(() -> policy.validate(agreement, action, actorId))
                .isInstanceOf(ConflictException.class);
    }

    @ParameterizedTest
    @EnumSource(AgreementAction.class)
    void rejectsOutsiderForAllActions(AgreementAction action) {
        SaleAgreement agreement = agreementInStatus(AgreementStatus.PROPOSED);
        assertThat(policy.allowedActions(agreement, OUTSIDER_ID)).isEmpty();
        assertThatThrownBy(() -> policy.validate(agreement, action, OUTSIDER_ID))
                .isInstanceOf(ForbiddenException.class);
    }
}
