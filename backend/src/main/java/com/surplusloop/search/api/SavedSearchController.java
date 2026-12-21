package com.surplusloop.search.api;

import com.surplusloop.search.api.dto.SavedSearchPatchRequest;
import com.surplusloop.search.api.dto.SavedSearchRequest;
import com.surplusloop.search.api.dto.SavedSearchResponse;
import com.surplusloop.search.application.SavedSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Saved searches", description = "Kayıtlı aramalar (eşleşme bildirimi için)")
@RestController
@RequestMapping("/api/saved-searches")
@RequiredArgsConstructor
@PreAuthorize("hasRole('BUYER')")
public class SavedSearchController {

    private final SavedSearchService service;

    @Operation(summary = "Kayıtlı arama oluşturur (en fazla 10)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SavedSearchResponse create(@Valid @RequestBody SavedSearchRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Kendi kayıtlı aramalarımı listeler")
    @GetMapping
    public List<SavedSearchResponse> mine() {
        return service.listMine();
    }

    @Operation(summary = "Ad değiştirir veya aramayı aktif/pasif yapar")
    @PatchMapping("/{id}")
    public SavedSearchResponse patch(@PathVariable Long id, @Valid @RequestBody SavedSearchPatchRequest request) {
        return service.patch(id, request);
    }

    @Operation(summary = "Kayıtlı aramayı siler")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
