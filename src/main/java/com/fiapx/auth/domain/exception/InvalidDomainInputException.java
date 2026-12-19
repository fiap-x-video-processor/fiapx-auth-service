package com.fiapx.auth.domain.exception;

/**
 * Thrown when input violates domain format or policy invariants.
 */
public class InvalidDomainInputException extends DomainException {

    public InvalidDomainInputException(String message) {
        super(message);
    }
}
