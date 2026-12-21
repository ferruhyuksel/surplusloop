package com.surplusloop.dashboard.application;

import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.listing.ListingDisplayStatus;
import com.surplusloop.dashboard.api.dto.AdminDashboardResponse;
import com.surplusloop.dashboard.api.dto.BuyerDashboardResponse;
import com.surplusloop.dashboard.api.dto.SellerDashboardResponse;
import com.surplusloop.dashboard.domain.report.TransactionRow;
import com.surplusloop.dashboard.infrastructure.DashboardQueryRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private static final int RECENT_DEALS = 5;
    private static final int TOP_DIAMETERS = 5;

    private final DashboardQueryRepository repo;

    @Override
    public SellerDashboardResponse sellerDashboard(long sellerId) {
        BigDecimal[] stock = repo.sellerStockTotals(sellerId);
        return new SellerDashboardResponse(
                repo.countSellerListings(sellerId, "PUBLISHED"),
                stock[0], stock[1], stock[2],
                repo.countSellerReservations(sellerId, "PENDING"),
                repo.countSellerCompleted(sellerId), repo.sellerRevenue(sellerId),
                repo.sellerPaidCommission(sellerId),
                repo.recentDealsOfSeller(sellerId, RECENT_DEALS));
    }

    @Override
    public BuyerDashboardResponse buyerDashboard(long buyerId) {
        BigDecimal[] done = repo.buyerCompletedTotals(buyerId);
        long[] counters = repo.buyerCounters(buyerId);
        return new BuyerDashboardResponse(
                repo.countBuyerActiveReservations(buyerId), repo.countBuyerOngoingDeals(buyerId),
                done[0].longValue(), done[1], done[2],
                counters[0], counters[1],
                repo.recentDealsOfBuyer(buyerId, RECENT_DEALS));
    }

    @Override
    public AdminDashboardResponse adminDashboard() {
        long[] platform = repo.platformCounts();
        // Hiç ilanı olmayan durumlar da 0 ile gelsin (grafik sabit eksen)
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ListingDisplayStatus s : ListingDisplayStatus.values()) byStatus.put(s.name(), 0L);
        byStatus.putAll(repo.listingCountsByDisplayStatus());
        return new AdminDashboardResponse(
                platform[0], platform[1], byStatus,
                repo.gmv(), repo.commissionByStatus("FINAL"), repo.commissionByStatus("ESTIMATED"),
                repo.avgHoursToFirstReservation(),
                repo.monthly(), repo.cityDistribution(), repo.topDiameters(TOP_DIAMETERS));
    }

    @Override
    public List<TransactionRow> transactions(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ValidationException("'from' tarihi 'to' tarihinden sonra olamaz");
        }
        return repo.transactions(from, to);
    }
}
