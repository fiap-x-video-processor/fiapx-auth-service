package com.fiapx.auth.infrastructure.persistence.adapter;

import com.fiapx.auth.domain.model.Email;
import com.fiapx.auth.domain.model.User;
import com.fiapx.auth.infrastructure.persistence.entity.UserJpaEntity;
import com.fiapx.auth.infrastructure.persistence.repository.SpringDataUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRepositoryAdapterTest {

    @Mock
    private SpringDataUserRepository jpaRepository;

    private UserRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new UserRepositoryAdapter(jpaRepository);
    }

    @Test
    void shouldSaveAndFindUser() {
        UUID id = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-19T18:00:00Z");
        User user = User.create(id, "Ana Silva", Email.of("ana@fiap.com.br"), "$2a$12$hash", now);
        UserJpaEntity entity = UserJpaEntity.fromDomain(user);

        when(jpaRepository.save(any(UserJpaEntity.class))).thenReturn(entity);
        when(jpaRepository.findByEmail("ana@fiap.com.br")).thenReturn(Optional.of(entity));
        when(jpaRepository.findById(id)).thenReturn(Optional.of(entity));
        when(jpaRepository.existsByEmail("ana@fiap.com.br")).thenReturn(true);

        assertThat(adapter.save(user).id()).isEqualTo(id);
        assertThat(adapter.findByEmail(Email.of("ana@fiap.com.br"))).isPresent();
        assertThat(adapter.findById(id)).isPresent();
        assertThat(adapter.existsByEmail(Email.of("ana@fiap.com.br"))).isTrue();
    }

    @Test
    void shouldLogAndRethrowWhenDatabaseOperationFails() {
        when(jpaRepository.findByEmail("ana@fiap.com.br"))
                .thenThrow(new DataAccessResourceFailureException("Connection refused"));

        assertThatThrownBy(() -> adapter.findByEmail(Email.of("ana@fiap.com.br")))
                .isInstanceOf(DataAccessResourceFailureException.class)
                .hasMessage("Connection refused");
    }
}
