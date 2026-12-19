package com.surplusloop.agreement.api;

import com.surplusloop.agreement.api.dto.AgreementResponse;
import com.surplusloop.agreement.api.dto.CancelAgreementRequest;
import com.surplusloop.agreement.api.dto.ProposeAgreementRequest;
import com.surplusloop.agreement.api.dto.RecordDeliveryRequest;
import com.surplusloop.agreement.api.dto.ScheduleDeliveryRequest;
import com.surplusloop.agreement.application.AgreementServiceImpl;
import com.surplusloop.agreement.domain.AgreementStatus;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AgreementController {

    private final AgreementServiceImpl agreementService;

    @PostMapping("/reservations/{reservationId}/agreement")
    @PreAuthorize("hasRole('SELLER')")
    @ResponseStatus(HttpStatus.CREATED)
    public AgreementResponse propose(@PathVariable Long reservationId,
                                     @Valid @RequestBody ProposeAgreementRequest request) {
        return agreementService.propose(reservationId, request);
    }

    @GetMapping("/agreements/{id}")
    @PreAuthorize("isAuthenticated()")
    public AgreementResponse getById(@PathVariable Long id) {
        return agreementService.getById(id);
    }

    @GetMapping("/agreements/mine")
    @PreAuthorize("isAuthenticated()")
    public List<AgreementResponse> listMine(@RequestParam(required = false) String role,
                                            @RequestParam(required = false) AgreementStatus status) {
        return agreementService.listMine(role, status);
    }

    @PostMapping("/agreements/{id}/confirm")
    @PreAuthorize("hasRole('BUYER')")
    public AgreementResponse confirm(@PathVariable Long id) {
        return agreementService.confirm(id);
    }

    @PostMapping("/agreements/{id}/schedule-delivery")
    @PreAuthorize("hasRole('SELLER')")
    public AgreementResponse scheduleDelivery(@PathVariable Long id,
                                              @Valid @RequestBody ScheduleDeliveryRequest request) {
        return agreementService.scheduleDelivery(id, request);
    }

    @PostMapping("/agreements/{id}/deliver")
    @PreAuthorize("hasRole('SELLER')")
    public AgreementResponse recordDelivery(@PathVariable Long id,
                                            @Valid @RequestBody RecordDeliveryRequest request) {
        return agreementService.recordDelivery(id, request);
    }

    @PostMapping("/agreements/{id}/complete")
    @PreAuthorize("hasRole('BUYER')")
    public AgreementResponse complete(@PathVariable Long id) {
        return agreementService.complete(id);
    }

    @PostMapping("/agreements/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public AgreementResponse cancel(@PathVariable Long id,
                                    @Valid @RequestBody CancelAgreementRequest request) {
        return agreementService.cancel(id, request);
    }
}
