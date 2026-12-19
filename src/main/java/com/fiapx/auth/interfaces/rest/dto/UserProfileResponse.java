package com.fiapx.auth.interfaces.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

/**
 * Response payload representing the currently authenticated user profile.
 */
public record UserProfileResponse(
        @Schema(description = "User identifier")
        UUID id,

        @Schema(description = "User full name")
        String name,

        @Schema(description = "User email")
        String email,

        @Schema(description = "Account creation timestamp (UTC)")
        Instant createdAt
) {
}
