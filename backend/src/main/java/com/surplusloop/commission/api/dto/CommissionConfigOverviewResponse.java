package com.surplusloop.commission.api.dto;

import java.util.List;

public record CommissionConfigOverviewResponse(
        CommissionConfigResponse active,
        List<CommissionConfigResponse> history
) {}
