package com.surplusloop.dashboard.infrastructure;

import com.surplusloop.dashboard.api.dto.AdminDashboardResponse.CityPoint;
import com.surplusloop.dashboard.api.dto.AdminDashboardResponse.DiameterPoint;
import com.surplusloop.dashboard.api.dto.AdminDashboardResponse.MonthlyPoint;
import com.surplusloop.dashboard.api.dto.DealRow;
import com.surplusloop.dashboard.domain.report.TransactionRow;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * Yalnızca okuma: tüm sorgular {@code v_dash_*} VIEW'leri üzerinden (db/views/R__yusuf_dashboard_views.sql).
 * Başkasının tablosuna yazma yok (Bölüm 11).
 */
@Repository
@RequiredArgsConstructor
public class DashboardQueryRepository {

    private static final List<String> OPEN_DEAL_STATUSES = List.of("PROPOSED", "AGREED", "DELIVERY_SCHEDULED", "DELIVERED");
    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");

    private final JdbcTemplate jdbc;

    // ---------- Satıcı ----------

    public long countSellerListings(long sellerId, String lifecycle) {
        return count("SELECT COUNT(*) FROM v_dash_seller_listings WHERE seller_id = ? AND lifecycle = ?", sellerId, lifecycle);
    }

    /** Yayın/satış sürecindeki ilanların [toplam, rezerve, satılan] tonajı (DRAFT ve WITHDRAWN hariç). */
    public BigDecimal[] sellerStockTotals(long sellerId) {
        return jdbc.queryForObject("""
                SELECT COALESCE(SUM(total_ton),0), COALESCE(SUM(reserved_ton),0), COALESCE(SUM(sold_ton),0)
                FROM v_dash_seller_listings WHERE seller_id = ? AND lifecycle IN ('PUBLISHED','CLOSED')""",
                (rs, i) -> new BigDecimal[]{rs.getBigDecimal(1), rs.getBigDecimal(2), rs.getBigDecimal(3)}, sellerId);
    }

    public long countSellerReservations(long sellerId, String status) {
        return count("SELECT COUNT(*) FROM v_dash_reservations WHERE seller_id = ? AND status = ?", sellerId, status);
    }

    public long countSellerCompleted(long sellerId) {
        return count("SELECT COUNT(*) FROM v_dash_agreements WHERE seller_id = ? AND status = 'COMPLETED'", sellerId);
    }

    public BigDecimal sellerRevenue(long sellerId) {
        return money("SELECT COALESCE(SUM(total_amount_try),0) FROM v_dash_agreements WHERE seller_id = ? AND status = 'COMPLETED'", sellerId);
    }

    public BigDecimal sellerPaidCommission(long sellerId) {
        return money("SELECT COALESCE(SUM(commission_amount_try),0) FROM v_dash_agreements WHERE seller_id = ? AND commission_status = 'FINAL'", sellerId);
    }

    public List<DealRow> recentDealsOfSeller(long sellerId, int limit) {
        return jdbc.query("""
                SELECT agreement_id, listing_id, listing_title, buyer_name AS counterparty, quantity_ton, total_amount_try,
                       commission_amount_try, status, created_at
                FROM v_dash_agreements WHERE seller_id = ? ORDER BY created_at DESC, agreement_id DESC LIMIT ?""",
                (rs, i) -> dealRow(rs), sellerId, limit);
    }

    // ---------- Alıcı ----------

    public long countBuyerActiveReservations(long buyerId) {
        return count("SELECT COUNT(*) FROM v_dash_reservations WHERE buyer_id = ? AND status IN ('PENDING','ACCEPTED')", buyerId);
    }

    public long countBuyerOngoingDeals(long buyerId) {
        String in = String.join(",", OPEN_DEAL_STATUSES.stream().map(s -> "'" + s + "'").toList());
        return count("SELECT COUNT(*) FROM v_dash_agreements WHERE buyer_id = ? AND status IN (" + in + ")", buyerId);
    }

    /** [adet, ton, TL] */
    public BigDecimal[] buyerCompletedTotals(long buyerId) {
        return jdbc.queryForObject("""
                SELECT COUNT(*), COALESCE(SUM(quantity_ton),0), COALESCE(SUM(total_amount_try),0)
                FROM v_dash_agreements WHERE buyer_id = ? AND status = 'COMPLETED'""",
                (rs, i) -> new BigDecimal[]{rs.getBigDecimal(1), rs.getBigDecimal(2), rs.getBigDecimal(3)}, buyerId);
    }

    /** [kayıtlı arama, okunmamış bildirim] */
    public long[] buyerCounters(long buyerId) {
        List<long[]> r = jdbc.query("SELECT saved_searches, unread_notifications FROM v_dash_buyer_counters WHERE user_id = ?",
                (rs, i) -> new long[]{rs.getLong(1), rs.getLong(2)}, buyerId);
        return r.isEmpty() ? new long[]{0, 0} : r.get(0);
    }

    public List<DealRow> recentDealsOfBuyer(long buyerId, int limit) {
        return jdbc.query("""
                SELECT agreement_id, listing_id, listing_title, seller_name AS counterparty, quantity_ton, total_amount_try,
                       commission_amount_try, status, created_at
                FROM v_dash_agreements WHERE buyer_id = ? ORDER BY created_at DESC, agreement_id DESC LIMIT ?""",
                (rs, i) -> dealRow(rs), buyerId, limit);
    }

    // ---------- Admin ----------

    public long[] platformCounts() {
        return jdbc.queryForObject("SELECT user_count, company_count FROM v_dash_platform_counts",
                (rs, i) -> new long[]{rs.getLong(1), rs.getLong(2)});
    }

    public Map<String, Long> listingCountsByDisplayStatus() {
        Map<String, Long> m = new LinkedHashMap<>();
        jdbc.query("SELECT display_status, COUNT(*) FROM v_dash_seller_listings GROUP BY display_status",
                rs -> { m.put(rs.getString(1), rs.getLong(2)); });
        return m;
    }

    /** Anlaşması yapılmış (AGREED ve sonrası) işlemlerin toplam tutarı. */
    public BigDecimal gmv() {
        return money("SELECT COALESCE(SUM(total_amount_try),0) FROM v_dash_agreements WHERE status IN ('AGREED','DELIVERY_SCHEDULED','DELIVERED','COMPLETED')");
    }

    public BigDecimal commissionByStatus(String commissionStatus) {
        return money("SELECT COALESCE(SUM(commission_amount_try),0) FROM v_dash_agreements WHERE commission_status = ?", commissionStatus);
    }

    public Double avgHoursToFirstReservation() {
        return jdbc.queryForObject(
                "SELECT AVG(EXTRACT(EPOCH FROM (first_reserved_at - published_at)) / 3600.0) FROM v_dash_first_reservation",
                Double.class);
    }

    public List<MonthlyPoint> monthly() {
        return jdbc.query("SELECT month, deal_count, volume_try, commission_try FROM v_dash_monthly ORDER BY month",
                (rs, i) -> new MonthlyPoint(rs.getString(1), rs.getLong(2), rs.getBigDecimal(3), rs.getBigDecimal(4)));
    }

    public List<CityPoint> cityDistribution() {
        return jdbc.query("SELECT city, listing_count, total_ton FROM v_dash_city_distribution ORDER BY listing_count DESC, city",
                (rs, i) -> new CityPoint(rs.getString(1), rs.getLong(2), rs.getBigDecimal(3)));
    }

    public List<DiameterPoint> topDiameters(int limit) {
        return jdbc.query("""
                SELECT diameter_mm, reservation_count, reserved_ton FROM v_dash_diameter_demand
                ORDER BY reservation_count DESC, reserved_ton DESC, diameter_mm LIMIT ?""",
                (rs, i) -> new DiameterPoint(rs.getInt(1), rs.getLong(2), rs.getBigDecimal(3)), limit);
    }

    /** CSV için: [from, to] (dahil, İstanbul saatiyle) aralığındaki tüm anlaşmalar. Sınır null olabilir. */
    public List<TransactionRow> transactions(LocalDate from, LocalDate to) {
        StringBuilder sql = new StringBuilder("""
                SELECT agreement_id, created_at, seller_name, buyer_name, listing_title, quantity_ton, unit_price_try,
                       total_amount_try, commission_amount_try, commission_status, status
                FROM v_dash_agreements WHERE 1=1""");
        List<Object> args = new ArrayList<>();
        if (from != null) {
            sql.append(" AND created_at >= ?");
            args.add(from.atStartOfDay(ZONE).toOffsetDateTime());
        }
        if (to != null) {
            sql.append(" AND created_at < ?");
            args.add(to.plusDays(1).atStartOfDay(ZONE).toOffsetDateTime());
        }
        sql.append(" ORDER BY created_at, agreement_id");
        return jdbc.query(sql.toString(), (rs, i) -> new TransactionRow(
                rs.getLong(1), rs.getObject(2, OffsetDateTime.class), rs.getString(3), rs.getString(4), rs.getString(5),
                rs.getBigDecimal(6), rs.getBigDecimal(7), rs.getBigDecimal(8), rs.getBigDecimal(9),
                rs.getString(10), rs.getString(11)), args.toArray());
    }

    // ---------- yardımcılar ----------

    private long count(String sql, Object... args) {
        Long v = jdbc.queryForObject(sql, Long.class, args);
        return v == null ? 0 : v;
    }

    private BigDecimal money(String sql, Object... args) {
        BigDecimal v = jdbc.queryForObject(sql, BigDecimal.class, args);
        return v == null ? BigDecimal.ZERO : v;
    }

    private static DealRow dealRow(java.sql.ResultSet rs) throws java.sql.SQLException {
        return new DealRow(rs.getLong("agreement_id"), rs.getLong("listing_id"), rs.getString("listing_title"),
                rs.getString("counterparty"), rs.getBigDecimal("quantity_ton"), rs.getBigDecimal("total_amount_try"),
                rs.getBigDecimal("commission_amount_try"), rs.getString("status"),
                rs.getObject("created_at", OffsetDateTime.class));
    }
}
