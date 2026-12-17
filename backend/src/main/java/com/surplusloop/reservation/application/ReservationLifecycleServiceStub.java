package com.surplusloop.reservation.application;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.reservation.ReservationLifecycleService;
import com.surplusloop.contracts.reservation.ReservationSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

// reservation/application/ReservationLifecycleServiceStub.java  (Emircan — gerçek gelince sil)
@Service @RequiredArgsConstructor
public class ReservationLifecycleServiceStub implements ReservationLifecycleService {
    private final JdbcTemplate jdbc;
    private ReservationSummary find(Long id) {
        try {
            return jdbc.queryForObject("SELECT * FROM reservations WHERE id=?", (rs, i) -> new ReservationSummary(
                rs.getLong("id"), rs.getLong("listing_id"), rs.getLong("buyer_id"), rs.getLong("seller_id"),
                rs.getBigDecimal("quantity_ton"), rs.getBigDecimal("unit_price_snapshot"), rs.getString("status"),
                rs.getTimestamp("expires_at") == null ? null : rs.getTimestamp("expires_at").toInstant()), id);
        } catch (EmptyResultDataAccessException e) { throw new NotFoundException("Reservation " + id + " not found"); }
    }
    public ReservationSummary getAcceptedForAgreement(Long id) {
        ReservationSummary r = find(id);
        if (!"ACCEPTED".equals(r.status())) throw new ConflictException("RESERVATION_NOT_ACCEPTED", "Reservation is not accepted");
        return r;
    }
    @Transactional(propagation = Propagation.MANDATORY)
    public void markConverted(Long id) {
        ReservationSummary r = find(id);
        jdbc.update("UPDATE listing_stocks SET reserved_ton = reserved_ton - ?, sold_ton = sold_ton + ? WHERE listing_id=?",
                r.quantityTon(), r.quantityTon(), r.listingId());
        jdbc.update("UPDATE reservations SET status='CONVERTED' WHERE id=?", id);
    }
    public boolean isParty(Long id, Long userId) {
        ReservationSummary r = find(id);
        return userId.equals(r.buyerId()) || userId.equals(r.sellerId());
    }
}
