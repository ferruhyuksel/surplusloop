package com.surplusloop.common;

import java.time.Instant;
import java.util.List;

/** Tüm hata cevaplarının standart formatı (Bölüm 8.1). */
public record ApiError(Instant timestamp, int status, String code, String message, String path,
                       List<FieldError> fieldErrors) {

    public record FieldError(String field, String message) {}

    public static ApiError of(int status, String code, String message, String path) {
        return new ApiError(Instant.now(), status, code, message, path, List.of());
    }

    public static ApiError of(int status, String code, String message, String path, List<FieldError> fieldErrors) {
        return new ApiError(Instant.now(), status, code, message, path, fieldErrors);
    }
}
