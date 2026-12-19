package com.surplusloop.commission.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.surplusloop.commission.domain.CommissionConfig;
import com.surplusloop.commission.domain.CommissionStrategy;
import com.surplusloop.commission.domain.CommissionStrategyResolver;
import com.surplusloop.commission.infrastructure.CommissionConfigRepository;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.commission.CommissionCalculator;
import com.surplusloop.contracts.commission.CommissionResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CommissionCalculatorImpl implements CommissionCalculator {

    private final CommissionConfigRepository configRepository;
    private final CommissionStrategyResolver strategyResolver;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public CommissionResult calculate(BigDecimal baseAmountTry) {
        CommissionStrategy.requirePositiveAmount(baseAmountTry);
        CommissionConfig config = configRepository.findByActiveTrue()
                .orElseThrow(() -> new NotFoundException("Active commission configuration not found"));

        JsonNode parameters = parseJson(config.getParametersJson());
        CommissionStrategy strategy = strategyResolver.resolve(config.getStrategyType());
        BigDecimal amount = strategy.calculate(baseAmountTry, parameters);

        return new CommissionResult(
                amount,
                config.getStrategyType().name(),
                config.getParametersJson(),
                config.getPayer().name()
        );
    }

    private JsonNode parseJson(String rawJson) {
        try {
            return objectMapper.readTree(rawJson);
        } catch (JsonProcessingException e) {
            throw new ValidationException("Invalid commission parameters JSON");
        }
    }
}
