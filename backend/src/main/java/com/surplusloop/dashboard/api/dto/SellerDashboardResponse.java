package com.surplusloop.dashboard.api.dto;

import java.math.BigDecimal;
import java.util.List;

public record SellerDashboardResponse(long activeListings,
                                      BigDecimal totalTon, BigDecimal reservedTon, BigDecimal soldTon,
                                      long pendingReservations,
                                      long completedDeals, BigDecimal completedRevenueTry,
                                      BigDecimal paidCommissionTry,
                                      List<DealRow> recentDeals) {}
