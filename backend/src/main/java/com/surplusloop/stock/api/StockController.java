package com.surplusloop.stock.api;

import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.stock.api.dto.StockResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Stok okuma uç noktası (Bölüm 8.5).
 */
@Tag(name = "Stock", description = "İlan stok durumu sorgulama")
@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class StockController {

    private final StockService stockService;

    @Operation(summary = "İlanın anlık stok özetini döner")
    @GetMapping("/{listingId}")
    public StockResponse getStock(@PathVariable Long listingId) {
        return StockResponse.from(stockService.get(listingId));
    }
}
