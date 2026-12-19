package com.fiapx.auth.domain.exception;

import java.util.UUID;

/**
 * Thrown when a requested user cannot be found.
 */
public class UserNotFoundException extends DomainException {

    public UserNotFoundException(UUID userId) {
        super("User not found for id: " + userId);
    }
}
