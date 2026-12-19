package com.surplusloop.commission.domain;

import com.surplusloop.common.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommissionStrategyResolverTest {

    private final CommissionStrategyResolver resolver = new CommissionStrategyResolver(List.of(
            new PercentageCommissionStrategy(),
            new TieredCommissionStrategy(),
            new FixedPlusPercentageCommissionStrategy()
    ));

    @Test
    void resolvesAllRegisteredStrategyTypes() {
        assertThat(resolver.resolve(CommissionStrategyType.PERCENTAGE))
                .isInstanceOf(PercentageCommissionStrategy.class);
        assertThat(resolver.resolve(CommissionStrategyType.TIERED))
                .isInstanceOf(TieredCommissionStrategy.class);
        assertThat(resolver.resolve(CommissionStrategyType.FIXED_PLUS_PERCENTAGE))
                .isInstanceOf(FixedPlusPercentageCommissionStrategy.class);
    }

    @Test
    void throwsOnNullType() {
        assertThatThrownBy(() -> resolver.resolve(null))
                .isInstanceOf(ValidationException.class);
    }
}
