package com.surplusloop.dashboard.api.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record AdminDashboardResponse(long userCount, long companyCount,
                                     Map<String, Long> listingsByStatus,
                                     BigDecimal gmvTry, BigDecimal commissionFinalTry, BigDecimal commissionEstimatedTry,
                                     Double avgHoursToFirstReservation,
                                     List<MonthlyPoint> monthly,
                                     List<CityPoint> cityDistribution,
                                     List<DiameterPoint> diameterDemand) {

    public record MonthlyPoint(String month, long dealCount, BigDecimal volumeTry, BigDecimal commissionTry) {}

    public record CityPoint(String city, long listingCount, BigDecimal totalTon) {}

    public record DiameterPoint(int diameterMm, long reservationCount, BigDecimal reservedTon) {}
}
