package com.surplusloop.contracts.stock;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class StockSnapshotJsonTest {

    @Test
    void jsonIncludesAvailableTon() throws Exception {
        var snapshot = new StockSnapshot(1L, new BigDecimal("10.000"), new BigDecimal("2.500"), new BigDecimal("1.000"));

        JsonNode json = new ObjectMapper().valueToTree(snapshot);

        assertThat(json.get("availableTon").decimalValue()).isEqualByComparingTo("6.500");
        assertThat(json.has("totalTon")).isTrue();
    }
}
