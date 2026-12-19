package com.fiapx.auth.infrastructure.security;

import com.fiapx.auth.domain.gateway.PasswordHasher;
import com.fiapx.auth.domain.model.RawPassword;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * BCrypt-based implementation of {@link PasswordHasher} with cost factor &gt;= 10.
 */
@Component
public class BCryptPasswordHasherAdapter implements PasswordHasher {

    private static final int MIN_STRENGTH = 10;

    private final BCryptPasswordEncoder encoder;

    public BCryptPasswordHasherAdapter(
            @Value("${fiapx.security.bcrypt-strength:12}") int strength) {
        if (strength < MIN_STRENGTH) {
            throw new IllegalArgumentException(
                    "BCrypt strength must be at least " + MIN_STRENGTH);
        }
        this.encoder = new BCryptPasswordEncoder(strength);
    }

    @Override
    public String hash(RawPassword rawPassword) {
        return encoder.encode(rawPassword.value());
    }

    @Override
    public boolean matches(String rawPassword, String passwordHash) {
        return encoder.matches(rawPassword, passwordHash);
    }
}
