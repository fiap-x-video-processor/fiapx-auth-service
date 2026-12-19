package com.fiapx.auth.application.usecase.register;

/**
 * Input command for registering a new user.
 */
public record RegisterUserInput(
        String name,
        String email,
        String password
) {
}
