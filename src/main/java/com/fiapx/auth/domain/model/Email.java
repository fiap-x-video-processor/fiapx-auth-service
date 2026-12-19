package com.fiapx.auth.domain.model;

import com.fiapx.auth.domain.exception.InvalidDomainInputException;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Value object representing a normalized and validated email address.
 */
public final class Email {

    private static final int MAX_LENGTH = 255;
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final String value;

    private Email(String value) {
        this.value = value;
    }

    /**
     * Parses, normalizes (trim + lowercase), and validates an email string.
     */
    public static Email of(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidDomainInputException("Email must not be blank");
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT);
        if (normalized.length() > MAX_LENGTH) {
            throw new InvalidDomainInputException("Email must not exceed " + MAX_LENGTH + " characters");
        }
        if (!EMAIL_PATTERN.matcher(normalized).matches()) {
            throw new InvalidDomainInputException("Invalid email format");
        }
        return new Email(normalized);
    }

    public String value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Email other)) {
            return false;
        }
        return value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
