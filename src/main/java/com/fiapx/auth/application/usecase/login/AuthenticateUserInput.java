package com.fiapx.auth.application.usecase.login;

/**
 * Input command for authenticating a user by email and password.
 */
public record AuthenticateUserInput(
        String email,
        String password
) {
}
