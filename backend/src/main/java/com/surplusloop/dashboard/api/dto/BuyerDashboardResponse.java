package com.surplusloop.dashboard.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record BuyerDashboardResponse(long activeReservations, long ongoingDeals,
                                     long completedPurchases, BigDecimal completedTon, BigDecimal completedSpendTry,
                                     long savedSearches, long unreadNotifications,
                                     List<DealRow> recentDeals) {}
