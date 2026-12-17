package com.surplusloop.user.application;

import com.surplusloop.common.exception.ValidationException;

import java.util.regex.Pattern;

/** Şifre kuralı: en az 8 karakter, en az 1 harf ve 1 rakam (FR-AUTH-01). Kayıt ve şifre değiştirmede ortak. */
public final class PasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 72; // BCrypt 72 byte'tan sonrasını yok sayar
    private static final Pattern LETTER = Pattern.compile("\\p{L}");
    private static final Pattern DIGIT = Pattern.compile("\\d");

    private PasswordPolicy() {
    }

    public static void validate(String password) {
        if (password == null || password.length() < MIN_LENGTH || password.length() > MAX_LENGTH
                || !LETTER.matcher(password).find() || !DIGIT.matcher(password).find()) {
            throw new ValidationException("WEAK_PASSWORD",
                    "Password must be 8-72 characters and contain at least one letter and one digit");
        }
    }
}
