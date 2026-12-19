package com.fiapx.auth.domain.exception;

/**
 * Thrown when attempting to register an email that already belongs to an existing user.
 */
public class UserAlreadyExistsException extends DomainException {

    public UserAlreadyExistsException(String email) {
        super("User already registered with email: " + email);
    }
}
