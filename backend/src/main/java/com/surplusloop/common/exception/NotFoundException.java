package com.surplusloop.common.exception;

import org.springframework.http.HttpStatus;

/** 404 — kaynak bulunamadı. */
public class NotFoundException extends ApiException {
    public NotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
    }
}
