package com.surplusloop.commission.api;

import com.surplusloop.commission.api.dto.CommissionConfigOverviewResponse;
import com.surplusloop.commission.api.dto.CommissionConfigResponse;
import com.surplusloop.commission.api.dto.CommissionRecordResponse;
import com.surplusloop.commission.api.dto.CreateCommissionConfigRequest;
import com.surplusloop.commission.application.CommissionAdminService;
import com.surplusloop.commission.domain.CommissionRecordStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class CommissionAdminController {

    private final CommissionAdminService commissionAdminService;

    @GetMapping("/commission-config")
    public CommissionConfigOverviewResponse getOverview() {
        return commissionAdminService.getOverview();
    }

    @PostMapping("/commission-config")
    @ResponseStatus(HttpStatus.CREATED)
    public CommissionConfigResponse createConfig(@Valid @RequestBody CreateCommissionConfigRequest request) {
        return commissionAdminService.createConfig(request);
    }

    @GetMapping("/commissions")
    public List<CommissionRecordResponse> listRecords(
            @RequestParam(required = false) CommissionRecordStatus status,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to) {
        return commissionAdminService.listRecords(status, from, to);
    }
}
