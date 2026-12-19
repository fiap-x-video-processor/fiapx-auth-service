package com.fiapx.auth.domain.exception;

/**
 * Base exception for all domain rule violations.
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }
}
