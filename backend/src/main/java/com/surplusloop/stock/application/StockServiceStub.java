package com.surplusloop.stock.application;

import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.stock.StockSnapshot;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

// stock/application/StockServiceStub.java  (sahibi Emircan — gerçek gelince sil)
@Service @RequiredArgsConstructor
public class StockServiceStub implements StockService {
    private final JdbcTemplate jdbc;
    public void initialize(Long id, BigDecimal total) {
        jdbc.update("INSERT INTO listing_stocks(listing_id,total_ton) VALUES (?,?)", id, total);
    }
    public void changeTotal(Long id, BigDecimal total) {
        jdbc.update("UPDATE listing_stocks SET total_ton=? WHERE listing_id=?", total, id);
    }
    public StockSnapshot get(Long id) {
        try {
            return jdbc.queryForObject("SELECT * FROM listing_stocks WHERE listing_id=?",
                (rs, i) -> new StockSnapshot(id, rs.getBigDecimal("total_ton"), rs.getBigDecimal("reserved_ton"), rs.getBigDecimal("sold_ton")), id);
        } catch (EmptyResultDataAccessException e) { throw new NotFoundException("Stock " + id + " not found"); }
    }
    public Map<Long, StockSnapshot> getAll(Collection<Long> ids) {
        return ids.stream().collect(Collectors.toMap(i -> i, this::get));
    }
    public void revertSale(Long id, BigDecimal q) {
        jdbc.update("UPDATE listing_stocks SET sold_ton = sold_ton - ? WHERE listing_id=?", q, id);
    }
}
