package com.fiapx.auth.domain.model;

import com.fiapx.auth.domain.exception.InvalidDomainInputException;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate root representing an authenticated user in the Identity &amp; Access context.
 */
public final class User {

    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 120;

    private final UUID id;
    private final String name;
    private final Email email;
    private final String passwordHash;
    private final Instant createdAt;
    private final Instant updatedAt;

    private User(
            UUID id,
            String name,
            Email email,
            String passwordHash,
            Instant createdAt,
            Instant updatedAt) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = validateName(name);
        this.email = Objects.requireNonNull(email, "email must not be null");
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new InvalidDomainInputException("Password hash must not be blank");
        }
        this.passwordHash = passwordHash;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt must not be null");
    }

    /**
     * Creates a new user entity with initial creation timestamps.
     */
    public static User create(UUID id, String name, Email email, String passwordHash, Instant now) {
        return new User(id, name, email, passwordHash, now, now);
    }

    /**
     * Reconstitutes an existing user entity from persistence.
     */
    public static User reconstitute(
            UUID id,
            String name,
            Email email,
            String passwordHash,
            Instant createdAt,
            Instant updatedAt) {
        return new User(id, name, email, passwordHash, createdAt, updatedAt);
    }

    private static String validateName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            throw new InvalidDomainInputException("Name must not be blank");
        }
        String trimmed = rawName.trim();
        if (trimmed.length() < MIN_NAME_LENGTH || trimmed.length() > MAX_NAME_LENGTH) {
            throw new InvalidDomainInputException(
                    "Name must be between " + MIN_NAME_LENGTH + " and " + MAX_NAME_LENGTH + " characters");
        }
        return trimmed;
    }

    public UUID id() {
        return id;
    }

    public String name() {
        return name;
    }

    public Email email() {
        return email;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
