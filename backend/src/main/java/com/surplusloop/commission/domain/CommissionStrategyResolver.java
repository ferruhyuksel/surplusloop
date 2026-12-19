package com.surplusloop.commission.domain;

import com.surplusloop.common.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class CommissionStrategyResolver {

    private final Map<CommissionStrategyType, CommissionStrategy> strategies;

    public CommissionStrategyResolver(List<CommissionStrategy> strategyList) {
        Map<CommissionStrategyType, CommissionStrategy> map = new EnumMap<>(CommissionStrategyType.class);
        for (CommissionStrategy strategy : strategyList) {
            map.put(strategy.type(), strategy);
        }
        this.strategies = Map.copyOf(map);
    }

    public CommissionStrategy resolve(CommissionStrategyType type) {
        if (type == null || !strategies.containsKey(type)) {
            throw new ValidationException("Unsupported commission strategy: " + type);
        }
        return strategies.get(type);
    }
}
