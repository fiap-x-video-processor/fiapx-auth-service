package com.fiapx.auth.domain.gateway;

import com.fiapx.auth.domain.model.Email;
import com.fiapx.auth.domain.model.User;

import java.util.Optional;
import java.util.UUID;

/**
 * Persistence gateway for {@link User} aggregates.
 */
public interface UserRepository {

    Optional<User> findByEmail(Email email);

    Optional<User> findById(UUID id);

    boolean existsByEmail(Email email);

    User save(User user);
}
