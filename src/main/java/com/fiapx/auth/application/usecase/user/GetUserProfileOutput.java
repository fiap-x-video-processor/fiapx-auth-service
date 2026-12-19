package com.fiapx.auth.application.usecase.user;

import java.time.Instant;
import java.util.UUID;

/**
 * Output DTO representing the authenticated user's profile.
 */
public record GetUserProfileOutput(
        UUID id,
        String name,
        String email,
        Instant createdAt
) {
}
