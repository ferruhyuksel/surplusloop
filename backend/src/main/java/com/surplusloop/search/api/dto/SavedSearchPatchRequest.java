package com.surplusloop.search.api.dto;

import jakarta.validation.constraints.Size;

public record SavedSearchPatchRequest(
        @Size(min = 1, max = 80, message = "Ad 1-80 karakter olmalı") String name,
        Boolean active) {}
