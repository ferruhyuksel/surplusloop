package com.surplusloop.commission.domain;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.surplusloop.common.exception.ValidationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CommissionStrategiesTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final PercentageCommissionStrategy percentage = new PercentageCommissionStrategy();
    private final TieredCommissionStrategy tiered = new TieredCommissionStrategy();
    private final FixedPlusPercentageCommissionStrategy fixedPlus = new FixedPlusPercentageCommissionStrategy();

    @ParameterizedTest
    @CsvSource({
            "100000.00, 3000.00",
            "333.50,    10.01",
            "100.50,    3.02",
            "1.00,      0.03"
    })
    void percentageCalculatesAndRoundsHalfUp(String baseAmount, String expected) throws Exception {
        JsonNode params = mapper.readTree("{\"rate\":0.03}");
        BigDecimal result = percentage.calculate(new BigDecimal(baseAmount), params);
        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void percentageRejectsNonPositiveAmountAndInvalidRate() throws Exception {
        JsonNode validParams = mapper.readTree("{\"rate\":0.03}");
        assertThatThrownBy(() -> percentage.calculate(BigDecimal.ZERO, validParams))
                .isInstanceOf(ValidationException.class);
        assertThatThrownBy(() -> percentage.calculate(new BigDecimal("-10"), validParams))
                .isInstanceOf(ValidationException.class);

        JsonNode tooHighRate = mapper.readTree("{\"rate\":0.25}");
        assertThatThrownBy(() -> percentage.validateParameters(tooHighRate))
                .isInstanceOf(ValidationException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "100000.00, 4000.00",
            "100000.01, 3000.00",
            "100000.50, 3000.02",
            "500000.00, 15000.00",
            "500000.01, 10000.00"
    })
    void tieredCalculatesBoundaryValuesAccurately(String baseAmount, String expected) throws Exception {
        JsonNode params = mapper.readTree("""
                {"tiers":[
                  {"upTo":100000,"rate":0.04},
                  {"upTo":500000,"rate":0.03},
                  {"upTo":null,"rate":0.02}
                ]}
                """);
        BigDecimal result = tiered.calculate(new BigDecimal(baseAmount), params);
        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void tieredRejectsInvalidTierConfigurations() throws Exception {
        JsonNode nonIncreasing = mapper.readTree("""
                {"tiers":[{"upTo":500000,"rate":0.04},{"upTo":100000,"rate":0.03},{"upTo":null,"rate":0.02}]}
                """);
        assertThatThrownBy(() -> tiered.validateParameters(nonIncreasing))
                .isInstanceOf(ValidationException.class);

        JsonNode missingNullLast = mapper.readTree("""
                {"tiers":[{"upTo":100000,"rate":0.04},{"upTo":500000,"rate":0.03}]}
                """);
        assertThatThrownBy(() -> tiered.validateParameters(missingNullLast))
                .isInstanceOf(ValidationException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "100000.00, 1750.00",
            "100.34,    251.51"
    })
    void fixedPlusPercentageCalculatesAndRoundsHalfUp(String baseAmount, String expected) throws Exception {
        JsonNode params = mapper.readTree("{\"fixed\":250,\"rate\":0.015}");
        BigDecimal result = fixedPlus.calculate(new BigDecimal(baseAmount), params);
        assertThat(result).isEqualByComparingTo(expected);
    }

    @Test
    void fixedPlusPercentageRejectsNegativeFixed() throws Exception {
        JsonNode negativeFixed = mapper.readTree("{\"fixed\":-5,\"rate\":0.015}");
        assertThatThrownBy(() -> fixedPlus.validateParameters(negativeFixed))
                .isInstanceOf(ValidationException.class);
    }
}
