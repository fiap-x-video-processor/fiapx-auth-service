package com.fiapx.auth.interfaces.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

/**
 * Response payload returned when a user is successfully registered.
 */
public record RegisterResponse(
        @Schema(description = "Generated user identifier")
        UUID id,

        @Schema(description = "Registered user name")
        String name,

        @Schema(description = "Normalized user email")
        String email,

        @Schema(description = "Account creation timestamp (UTC)")
        Instant createdAt
) {
}
