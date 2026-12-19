package com.fiapx.auth.domain.exception;

/**
 * Thrown when email or password does not match any registered user.
 */
public class InvalidCredentialsException extends DomainException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
