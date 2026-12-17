package com.surplusloop.common.exception;

import org.springframework.http.HttpStatus;

/** 400 — iş kuralı seviyesinde doğrulama hatası. */
public class ValidationException extends ApiException {
    public ValidationException(String message) {
        this("VALIDATION_ERROR", message);
    }

    public ValidationException(String code, String message) {
        super(HttpStatus.BAD_REQUEST, code, message);
    }
}
