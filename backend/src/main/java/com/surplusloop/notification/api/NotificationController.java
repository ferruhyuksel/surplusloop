package com.surplusloop.notification.api;

import com.surplusloop.common.PageResponse;
import com.surplusloop.notification.api.dto.NotificationResponse;
import com.surplusloop.notification.application.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Tag(name = "Notifications", description = "Bildirim merkezi")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private final NotificationService service;

    @Operation(summary = "Bildirimlerimi listeler")
    @GetMapping
    public PageResponse<NotificationResponse> list(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.listMine(unreadOnly, page, size);
    }

    @Operation(summary = "Okunmamış bildirim sayısı")
    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount() {
        return Map.of("count", service.unreadCount());
    }

    @Operation(summary = "Bildirimi okundu işaretler")
    @PatchMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id) {
        return service.markRead(id);
    }

    @Operation(summary = "Tüm bildirimleri okundu işaretler")
    @PatchMapping("/read-all")
    public Map<String, Integer> readAll() {
        return Map.of("updated", service.markAllRead());
    }
}
