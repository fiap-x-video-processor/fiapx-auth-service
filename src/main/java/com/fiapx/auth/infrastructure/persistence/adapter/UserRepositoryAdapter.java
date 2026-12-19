package com.fiapx.auth.infrastructure.persistence.adapter;

import com.fiapx.auth.domain.gateway.UserRepository;
import com.fiapx.auth.domain.model.Email;
import com.fiapx.auth.domain.model.User;
import com.fiapx.auth.infrastructure.persistence.entity.UserJpaEntity;
import com.fiapx.auth.infrastructure.persistence.repository.SpringDataUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * JPA-backed implementation of {@link UserRepository}.
 */
@Repository
public class UserRepositoryAdapter implements UserRepository {

    private static final Logger log = LoggerFactory.getLogger(UserRepositoryAdapter.class);

    private final SpringDataUserRepository jpaRepository;

    public UserRepositoryAdapter(SpringDataUserRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return execute("findByEmail", () -> jpaRepository.findByEmail(email.value()).map(UserJpaEntity::toDomain));
    }

    @Override
    public Optional<User> findById(UUID id) {
        return execute("findById", () -> jpaRepository.findById(id).map(UserJpaEntity::toDomain));
    }

    @Override
    public boolean existsByEmail(Email email) {
        return execute("existsByEmail", () -> jpaRepository.existsByEmail(email.value()));
    }

    @Override
    public User save(User user) {
        return execute("save", () -> {
            UserJpaEntity saved = jpaRepository.save(UserJpaEntity.fromDomain(user));
            return saved.toDomain();
        });
    }

    private <T> T execute(String operation, Supplier<T> action) {
        try {
            return action.get();
        } catch (RuntimeException ex) {
            log.error("Database operation failed operation={} repository={}",
                    operation, getClass().getSimpleName(), ex);
            throw ex;
        }
    }
}
