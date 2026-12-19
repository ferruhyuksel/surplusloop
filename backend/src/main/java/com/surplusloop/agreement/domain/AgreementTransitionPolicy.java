package com.surplusloop.agreement.domain;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.ForbiddenException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class AgreementTransitionPolicy {

    public enum PartyRole {
        SELLER,
        BUYER,
        EITHER
    }

    private record Rule(Set<AgreementStatus> allowedFrom, AgreementStatus targetStatus, PartyRole requiredRole) {}

    private final Map<AgreementAction, Rule> rules;

    public AgreementTransitionPolicy() {
        Map<AgreementAction, Rule> map = new EnumMap<>(AgreementAction.class);
        map.put(AgreementAction.CONFIRM,
                new Rule(Set.of(AgreementStatus.PROPOSED), AgreementStatus.AGREED, PartyRole.BUYER));
        map.put(AgreementAction.SCHEDULE_DELIVERY,
                new Rule(Set.of(AgreementStatus.AGREED), AgreementStatus.DELIVERY_SCHEDULED, PartyRole.SELLER));
        map.put(AgreementAction.RECORD_DELIVERY,
                new Rule(Set.of(AgreementStatus.DELIVERY_SCHEDULED), AgreementStatus.DELIVERED, PartyRole.SELLER));
        map.put(AgreementAction.COMPLETE,
                new Rule(Set.of(AgreementStatus.DELIVERED), AgreementStatus.COMPLETED, PartyRole.BUYER));
        map.put(AgreementAction.CANCEL,
                new Rule(Set.of(AgreementStatus.PROPOSED, AgreementStatus.AGREED, AgreementStatus.DELIVERY_SCHEDULED),
                        AgreementStatus.CANCELLED, PartyRole.EITHER));
        this.rules = Map.copyOf(map);
    }

    public AgreementStatus validate(SaleAgreement agreement, AgreementAction action, Long actorUserId) {
        if (!agreement.isParty(actorUserId)) {
            throw new ForbiddenException("Only agreement parties can perform this action");
        }
        Rule rule = rules.get(action);
        if (rule == null || !rule.allowedFrom().contains(agreement.getStatus())) {
            throw new ConflictException(
                    "INVALID_STATE_TRANSITION",
                    "Action " + action + " is not allowed when agreement status is " + agreement.getStatus()
            );
        }
        if (!matchesRole(agreement, actorUserId, rule.requiredRole())) {
            throw new ForbiddenException("Only " + rule.requiredRole() + " can perform " + action);
        }
        return rule.targetStatus();
    }

    public List<AgreementAction> allowedActions(SaleAgreement agreement, Long userId) {
        if (userId == null || !agreement.isParty(userId)) {
            return List.of();
        }
        List<AgreementAction> result = new ArrayList<>();
        for (AgreementAction action : AgreementAction.values()) {
            Rule rule = rules.get(action);
            if (rule != null
                    && rule.allowedFrom().contains(agreement.getStatus())
                    && matchesRole(agreement, userId, rule.requiredRole())) {
                result.add(action);
            }
        }
        return result;
    }

    private boolean matchesRole(SaleAgreement agreement, Long userId, PartyRole role) {
        return switch (role) {
            case SELLER -> agreement.isSeller(userId);
            case BUYER -> agreement.isBuyer(userId);
            case EITHER -> agreement.isParty(userId);
        };
    }
}
