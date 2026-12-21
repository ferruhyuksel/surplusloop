package com.surplusloop.commission.api;

import com.surplusloop.contracts.commission.CommissionCalculator;
import com.surplusloop.contracts.commission.CommissionResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/commission")
@RequiredArgsConstructor
public class CommissionPreviewController {

    private final CommissionCalculator commissionCalculator;

    @GetMapping("/preview")
    public CommissionResult preview(@RequestParam BigDecimal amount) {
        return commissionCalculator.calculate(amount);
    }
}
