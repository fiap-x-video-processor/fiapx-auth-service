package com.fiapx.auth.domain.gateway;

import com.fiapx.auth.domain.model.RawPassword;

/**
 * Port for secure one-way password hashing and verification.
 */
public interface PasswordHasher {

    String hash(RawPassword rawPassword);

    boolean matches(String rawPassword, String passwordHash);
}
