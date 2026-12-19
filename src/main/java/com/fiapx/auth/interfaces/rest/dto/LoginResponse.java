package com.fiapx.auth.interfaces.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

/**
 * Response payload returned upon successful login with RS256 JWT.
 */
public record LoginResponse(
        @Schema(description = "Signed JWT RS256 access token")
        String accessToken,

        @Schema(description = "Token type", example = "Bearer")
        String tokenType,

        @Schema(description = "Token expiration time in seconds", example = "3600")
        long expiresIn,

        @Schema(description = "Authenticated user summary")
        UserSummary user
) {
    public record UserSummary(
            UUID id,
            String name,
            String email
    ) {
    }
}
