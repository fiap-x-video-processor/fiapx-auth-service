package com.fiapx.auth.application.usecase.register;

import java.time.Instant;
import java.util.UUID;

/**
 * Output DTO returned after registering a new user.
 */
public record RegisterUserOutput(
        UUID id,
        String name,
        String email,
        Instant createdAt
) {
}
