package com.surplusloop.common.exception;

import org.springframework.http.HttpStatus;

/** 403 — yetki veya sahiplik yok. */
public class ForbiddenException extends ApiException {
    public ForbiddenException(String message) {
        this("FORBIDDEN", message);
    }

    public ForbiddenException(String code, String message) {
        super(HttpStatus.FORBIDDEN, code, message);
    }
}
