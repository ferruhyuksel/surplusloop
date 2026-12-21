package com.surplusloop.dashboard.api;

import com.surplusloop.contracts.user.CurrentUserProvider;
import com.surplusloop.dashboard.api.dto.AdminDashboardResponse;
import com.surplusloop.dashboard.api.dto.BuyerDashboardResponse;
import com.surplusloop.dashboard.api.dto.SellerDashboardResponse;
import com.surplusloop.dashboard.application.DashboardService;
import com.surplusloop.dashboard.domain.report.CsvTransactionExporter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Dashboard uç noktaları (Bölüm 8.7). Veri kapsamı her zaman oturumdaki kullanıcıdır (IDOR yok). */
@Tag(name = "Dashboard", description = "Satıcı / alıcı / admin panoları ve raporlar")
@RestController
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final CurrentUserProvider currentUser;

    @Operation(summary = "Satıcı panosu")
    @PreAuthorize("hasRole('SELLER')")
    @GetMapping("/api/dashboard/seller")
    public SellerDashboardResponse seller() {
        return dashboardService.sellerDashboard(currentUser.currentUserId());
    }

    @Operation(summary = "Alıcı panosu")
    @PreAuthorize("hasRole('BUYER')")
    @GetMapping("/api/dashboard/buyer")
    public BuyerDashboardResponse buyer() {
        return dashboardService.buyerDashboard(currentUser.currentUserId());
    }

    @Operation(summary = "Platform panosu")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/admin/dashboard")
    public AdminDashboardResponse admin() {
        return dashboardService.adminDashboard();
    }

    @Operation(summary = "İşlem raporu (CSV, UTF-8 BOM)")
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/api/admin/reports/transactions.csv", produces = "text/csv;charset=UTF-8")
    public ResponseEntity<byte[]> transactionsCsv(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        try (OutputStreamWriter w = new OutputStreamWriter(buf, StandardCharsets.UTF_8)) {
            new CsvTransactionExporter(dashboardService.transactions(from, to)).export(w);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename("surplusloop-islemler.csv").build().toString())
                .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
                .body(buf.toByteArray());
    }
}
