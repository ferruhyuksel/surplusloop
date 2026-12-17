package com.surplusloop.common.exception;

import org.springframework.http.HttpStatus;

/** 429 — çok fazla deneme (örn. login kilidi). */
public class TooManyRequestsException extends ApiException {
    public TooManyRequestsException(String code, String message) {
        super(HttpStatus.TOO_MANY_REQUESTS, code, message);
    }
}
