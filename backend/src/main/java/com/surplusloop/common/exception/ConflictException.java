package com.surplusloop.common.exception;

import org.springframework.http.HttpStatus;

/** 409 — iş kuralı ihlali; code Bölüm 7'deki hata kodlarından biri (örn. INSUFFICIENT_QUANTITY). */
public class ConflictException extends ApiException {
    public ConflictException(String code, String message) {
        super(HttpStatus.CONFLICT, code, message);
    }
}
