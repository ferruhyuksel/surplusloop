package com.surplusloop.dashboard;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.dashboard.api.dto.AdminDashboardResponse;
import com.surplusloop.dashboard.api.dto.BuyerDashboardResponse;
import com.surplusloop.dashboard.api.dto.SellerDashboardResponse;
import com.surplusloop.dashboard.application.DashboardService;
import com.surplusloop.support.AbstractIntegrationTest;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** TC-DSH-01..07 — KPI'lar fixture ile doğru hesaplanıyor (FR-DSH-01, FR-DSH-02). */
@Sql("/sql/yusuf/dashboard-fixture.sql")
class DashboardServiceIT extends AbstractIntegrationTest {

    @Autowired DashboardService service;

    private static void eq(BigDecimal actual, String expected) {
        assertThat(actual).isEqualByComparingTo(expected);
    }

    @Test
    void sellerKpisExcludeDraftAndOtherSellers() {
        SellerDashboardResponse r = service.sellerDashboard(601);

        assertThat(r.activeListings()).isEqualTo(1);          // 601 PUBLISHED (602 CLOSED, 603 DRAFT)
        eq(r.totalTon(), "15");                               // 10 + 5, taslak (3) hariç
        eq(r.reservedTon(), "3");
        eq(r.soldTon(), "7");
        assertThat(r.pendingReservations()).isEqualTo(1);
        assertThat(r.completedDeals()).isEqualTo(1);
        eq(r.completedRevenueTry(), "42000");
        eq(r.paidCommissionTry(), "1260");                    // yalnız FINAL
        assertThat(r.recentDeals()).extracting("agreementId").containsExactly(661L, 662L);
        assertThat(r.recentDeals().get(0).counterpartyName()).isEqualTo("Dash Alıcı Ltd.");
    }

    @Test
    void sellerWithNothingGetsZeros() {
        SellerDashboardResponse r = service.sellerDashboard(999);
        assertThat(r.activeListings()).isZero();
        eq(r.totalTon(), "0");
        eq(r.completedRevenueTry(), "0");
        assertThat(r.recentDeals()).isEmpty();
    }

    @Test
    void buyerKpis() {
        BuyerDashboardResponse r = service.buyerDashboard(602);

        assertThat(r.activeReservations()).isEqualTo(1);      // 651 PENDING (652 CONVERTED sayılmaz)
        assertThat(r.ongoingDeals()).isZero();
        assertThat(r.completedPurchases()).isEqualTo(1);
        eq(r.completedTon(), "2");
        eq(r.completedSpendTry(), "42000");
        assertThat(r.savedSearches()).isEqualTo(1);
        assertThat(r.unreadNotifications()).isEqualTo(1);
        assertThat(r.recentDeals()).hasSize(1);
    }

    @Test
    void buyerWithOngoingDeal() {
        BuyerDashboardResponse r = service.buyerDashboard(604);
        assertThat(r.activeReservations()).isEqualTo(1);      // 654 ACCEPTED
        assertThat(r.ongoingDeals()).isEqualTo(1);            // 662 DELIVERY_SCHEDULED
        assertThat(r.completedPurchases()).isZero();
        assertThat(r.recentDeals().get(0).counterpartyName()).isEqualTo("Yusuf Demir A.Ş.");
    }

    @Test
    void adminKpisAndMonthlySeries() {
        AdminDashboardResponse r = service.adminDashboard();

        assertThat(r.userCount()).isEqualTo(5);
        assertThat(r.companyCount()).isEqualTo(3);
        assertThat(r.listingsByStatus()).containsEntry("AVAILABLE", 1L).containsEntry("SOLD", 1L)
                .containsEntry("DRAFT", 1L).containsEntry("RESERVED", 1L).containsEntry("WITHDRAWN", 0L);
        eq(r.gmvTry(), "142000");
        eq(r.commissionFinalTry(), "1260");
        eq(r.commissionEstimatedTry(), "3000");
        assertThat(r.avgHoursToFirstReservation()).isCloseTo(40.0, within(0.01));

        assertThat(r.monthly()).hasSize(12);
        assertThat(r.monthly().stream().mapToLong(AdminDashboardResponse.MonthlyPoint::dealCount).sum()).isEqualTo(2);
        eq(r.monthly().stream().map(AdminDashboardResponse.MonthlyPoint::volumeTry)
                .reduce(BigDecimal.ZERO, BigDecimal::add), "142000");
        eq(r.monthly().stream().map(AdminDashboardResponse.MonthlyPoint::commissionTry)
                .reduce(BigDecimal.ZERO, BigDecimal::add), "4260");
    }

    @Test
    void adminCityAndDiameterDistribution() {
        AdminDashboardResponse r = service.adminDashboard();

        // PUBLISHED/CLOSED ilanlar: İzmir 1 (601), Ankara 2 (602, 604)
        assertThat(r.cityDistribution()).extracting("city", "listingCount")
                .containsExactly(org.assertj.core.groups.Tuple.tuple("Ankara", 2L),
                                 org.assertj.core.groups.Tuple.tuple("İzmir", 1L));
        // Çap talebi: Ø16 -> 2 rezervasyon (5 t), sonra Ø12 (5 t) ve Ø20 (4 t)
        assertThat(r.diameterDemand()).extracting("diameterMm", "reservationCount")
                .containsExactly(org.assertj.core.groups.Tuple.tuple(16, 2L),
                                 org.assertj.core.groups.Tuple.tuple(12, 1L),
                                 org.assertj.core.groups.Tuple.tuple(20, 1L));
    }

    @Test
    void transactionRangeFilterAndInvalidRange() {
        assertThat(service.transactions(null, null)).hasSize(2);
        assertThat(service.transactions(LocalDate.now().plusDays(1), null)).isEmpty();
        assertThatThrownBy(() -> service.transactions(LocalDate.now(), LocalDate.now().minusDays(1)))
                .isInstanceOf(ValidationException.class);
    }
}
