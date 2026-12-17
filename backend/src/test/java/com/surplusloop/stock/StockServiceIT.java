package com.surplusloop.stock;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.contracts.events.ListingSoldOutEvent;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * TC-STK-06..08 — Stok servisi, REST ucu ve PostgreSQL CHECK kısıtı entegrasyon testleri.
 */
@Sql("/sql/emircan/reservation-fixture.sql")
@RecordApplicationEvents
class StockServiceIT extends AbstractIntegrationTest {

    @Autowired StockService stockService;
    @Autowired ApplicationEvents applicationEvents;

    @Test
    void getStockEndpointReturnsSnapshotWithAvailableTonAndGetAllWorks() throws Exception {
        mvc.perform(get("/api/stocks/405"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listingId").value(405))
                .andExpect(jsonPath("$.totalTon").value(10.0))
                .andExpect(jsonPath("$.reservedTon").value(2.0))
                .andExpect(jsonPath("$.soldTon").value(3.0))
                .andExpect(jsonPath("$.availableTon").value(5.0));

        mvc.perform(get("/api/stocks/9999"))
                .andExpect(status().isNotFound());

        Map<Long, StockSnapshot> map = stockService.getAll(List.of(401L, 405L));
        assertThat(map).containsKeys(401L, 405L);
        assertThat(map.get(405L).availableTon()).isEqualByComparingTo("5.000");
    }

    @Test
    void changeTotalAndRevertSaleRespectCommittedAndEmitSoldOutEvent() {
        // 405: total=10, reserved=2, sold=3 → committed=5
        assertThatThrownBy(() -> stockService.changeTotal(405L, new BigDecimal("4.999")))
                .isInstanceOf(ConflictException.class)
                .extracting("code")
                .isEqualTo("TOTAL_BELOW_COMMITTED");

        stockService.revertSale(405L, new BigDecimal("1.000"));
        assertThat(stockService.get(405L).soldTon()).isEqualByComparingTo("2.000");
        assertThat(stockService.get(405L).availableTon()).isEqualByComparingTo("6.000");

        // 403: total=6, reserved=3, sold=3 → reserved sıfırlanırsa sold=total yapılabilir
        jdbc.update("UPDATE listing_stocks SET reserved_ton = 0 WHERE listing_id = 403");
        stockService.changeTotal(403L, new BigDecimal("3.000"));
        assertThat(applicationEvents.stream(ListingSoldOutEvent.class)
                .filter(e -> e.listingId().equals(403L))
                .count()).isEqualTo(1);
    }

    @Test
    void databaseCheckConstraintRejectsOversellAndNegativeValues() {
        assertThatThrownBy(() -> jdbc.update(
                "UPDATE listing_stocks SET reserved_ton = 8.000 WHERE listing_id = 405"))
                .isInstanceOf(DataIntegrityViolationException.class);

        assertThatThrownBy(() -> jdbc.update(
                "UPDATE listing_stocks SET sold_ton = -0.001 WHERE listing_id = 405"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
