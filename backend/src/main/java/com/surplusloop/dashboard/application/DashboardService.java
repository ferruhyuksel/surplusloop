package com.surplusloop.dashboard.application;

import com.surplusloop.dashboard.api.dto.AdminDashboardResponse;
import com.surplusloop.dashboard.api.dto.BuyerDashboardResponse;
import com.surplusloop.dashboard.api.dto.SellerDashboardResponse;
import com.surplusloop.dashboard.domain.report.TransactionRow;
import java.time.LocalDate;
import java.util.List;

public interface DashboardService {

    SellerDashboardResponse sellerDashboard(long sellerId);

    BuyerDashboardResponse buyerDashboard(long buyerId);

    AdminDashboardResponse adminDashboard();

    List<TransactionRow> transactions(LocalDate from, LocalDate to);
}
