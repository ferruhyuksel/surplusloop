package com.surplusloop.listing.application;

import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.listing.ListingLifecycle;
import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.listing.ListingSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

// listing/application/ListingQueryServiceStub.java  (sahibi Seyyidziya — gerçek gelince sil)
@Service @RequiredArgsConstructor
public class ListingQueryServiceStub implements ListingQueryService {
    private final JdbcTemplate jdbc;
    public ListingSummary getSummary(Long id) {
        try {
            return jdbc.queryForObject("""
                SELECT l.*, c.name AS company_name,
                       (SELECT p.file_id FROM listing_photos p WHERE p.listing_id=l.id ORDER BY p.sort_order LIMIT 1) AS cover
                FROM listings l JOIN companies c ON c.id = l.company_id WHERE l.id = ?""",
                (rs, i) -> new ListingSummary(rs.getLong("id"), rs.getLong("seller_id"), rs.getLong("company_id"),
                    rs.getString("company_name"), rs.getString("title"), rs.getInt("diameter_mm"),
                    rs.getString("steel_grade"), rs.getString("length_type"), rs.getString("material_condition"),
                    rs.getBoolean("has_mill_certificate"), rs.getString("city"), rs.getString("district"),
                    rs.getBigDecimal("unit_price_try"), rs.getBigDecimal("min_order_ton"),
                    ListingLifecycle.valueOf(rs.getString("lifecycle")),
                    (Long) rs.getObject("cover"),
                    rs.getTimestamp("published_at") == null ? null : rs.getTimestamp("published_at").toInstant()),
                id);
        } catch (EmptyResultDataAccessException e) { throw new NotFoundException("Listing " + id + " not found"); }
    }
    public boolean isPublished(Long id) { return getSummary(id).lifecycle() == ListingLifecycle.PUBLISHED; }
}
