package com.fiapx.auth.interfaces.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request payload for authenticating a user.
 */
public record LoginRequest(
        @Schema(description = "Registered user email", example = "ana.silva@fiap.com.br")
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @Schema(description = "User password", example = "SenhaForte123")
        @NotBlank(message = "Password is required")
        String password
) {
}
