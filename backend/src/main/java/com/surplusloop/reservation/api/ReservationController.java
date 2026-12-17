package com.surplusloop.reservation.api;

import com.surplusloop.common.PageResponse;
import com.surplusloop.reservation.api.dto.CancelReservationRequest;
import com.surplusloop.reservation.api.dto.CreateReservationRequest;
import com.surplusloop.reservation.api.dto.RejectReservationRequest;
import com.surplusloop.reservation.api.dto.ReservationResponse;
import com.surplusloop.reservation.application.ReservationService;
import com.surplusloop.reservation.domain.ReservationStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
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

/**
 * Rezervasyon REST uç noktaları (Bölüm 8.5).
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
@Tag(name = "Reservations", description = "İlan miktar rezervasyonu ve onay akışı")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReservationController {

    private static final int MAX_PAGE_SIZE = 50;

    private final ReservationService reservationService;

    @Operation(summary = "Bir ilandan belirli miktarda rezervasyon oluşturur")
    @PostMapping("/listings/{listingId}/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('BUYER')")
    public ReservationResponse create(@PathVariable Long listingId,
                                      @Valid @RequestBody CreateReservationRequest request) {
        return reservationService.create(listingId, request);
    }

    @Operation(summary = "Alıcının kendi rezervasyonlarını listeler")
    @GetMapping("/reservations/mine")
    @PreAuthorize("hasRole('BUYER')")
    public PageResponse<ReservationResponse> getMine(
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return reservationService.getMine(status, pageOf(page, size));
    }

    @Operation(summary = "Satıcının ilanlarına gelen rezervasyonları listeler")
    @GetMapping("/reservations/incoming")
    @PreAuthorize("hasRole('SELLER')")
    public PageResponse<ReservationResponse> getIncoming(
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) Long listingId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return reservationService.getIncoming(status, listingId, pageOf(page, size));
    }

    @Operation(summary = "Rezervasyon detayını döner (taraflar veya ADMIN)")
    @GetMapping("/reservations/{id}")
    @PreAuthorize("isAuthenticated()")
    public ReservationResponse getById(@PathVariable Long id) {
        return reservationService.getById(id);
    }

    @Operation(summary = "Bekleyen rezervasyonu kabul eder (ilan sahibi)")
    @PostMapping("/reservations/{id}/accept")
    @PreAuthorize("hasRole('SELLER')")
    public ReservationResponse accept(@PathVariable Long id) {
        return reservationService.accept(id);
    }

    @Operation(summary = "Bekleyen rezervasyonu gerekçeyle reddeder ve stoğu iade eder (ilan sahibi)")
    @PostMapping("/reservations/{id}/reject")
    @PreAuthorize("hasRole('SELLER')")
    public ReservationResponse reject(@PathVariable Long id,
                                      @Valid @RequestBody RejectReservationRequest request) {
        return reservationService.reject(id, request);
    }

    @Operation(summary = "Aktif rezervasyonu iptal eder ve stoğu iade eder (taraflar)")
    @PostMapping("/reservations/{id}/cancel")
    @PreAuthorize("isAuthenticated()")
    public ReservationResponse cancel(@PathVariable Long id,
                                      @Valid @RequestBody(required = false) CancelReservationRequest request) {
        return reservationService.cancel(id, request);
    }

    private static PageRequest pageOf(int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize);
    }
}
