package com.fiapx.auth.domain.model;

import com.fiapx.auth.domain.exception.InvalidDomainInputException;

/**
 * Value object enforcing the domain's minimum password strength policy.
 */
public final class RawPassword {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 100;

    private final String value;

    private RawPassword(String value) {
        this.value = value;
    }

    /**
     * Validates a raw password against length and complexity requirements.
     */
    public static RawPassword of(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidDomainInputException("Password must not be blank");
        }
        if (raw.length() < MIN_LENGTH || raw.length() > MAX_LENGTH) {
            throw new InvalidDomainInputException(
                    "Password must be between " + MIN_LENGTH + " and " + MAX_LENGTH + " characters");
        }
        boolean hasLetter = raw.chars().anyMatch(Character::isLetter);
        boolean hasDigit = raw.chars().anyMatch(Character::isDigit);
        if (!hasLetter || !hasDigit) {
            throw new InvalidDomainInputException(
                    "Password must contain at least one letter and one digit");
        }
        return new RawPassword(raw);
    }

    public String value() {
        return value;
    }
}
