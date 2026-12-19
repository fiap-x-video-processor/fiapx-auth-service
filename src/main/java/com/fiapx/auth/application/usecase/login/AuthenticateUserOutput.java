package com.fiapx.auth.application.usecase.login;

import java.util.UUID;

/**
 * Output DTO returned upon successful authentication.
 */
public record AuthenticateUserOutput(
        String accessToken,
        String tokenType,
        long expiresIn,
        UUID userId,
        String name,
        String email
) {
}
