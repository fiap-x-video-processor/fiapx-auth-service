package com.fiapx.auth.domain.model;

import com.fiapx.auth.domain.exception.InvalidDomainInputException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserTest {

    @Test
    void shouldCreateAndTrimUser() {
        UUID id = UUID.randomUUID();
        Email email = Email.of("ana@fiap.com.br");
        Instant now = Instant.parse("2026-12-13T12:00:00Z");

        User user = User.create(id, "  Ana Silva  ", email, "$2a$10$hash", now);

        assertThat(user.id()).isEqualTo(id);
        assertThat(user.name()).isEqualTo("Ana Silva");
        assertThat(user.email()).isEqualTo(email);
        assertThat(user.passwordHash()).isEqualTo("$2a$10$hash");
        assertThat(user.createdAt()).isEqualTo(now);
        assertThat(user.updatedAt()).isEqualTo(now);
    }

    @Test
    void shouldReconstituteExistingUser() {
        UUID id = UUID.randomUUID();
        Email email = Email.of("ana@fiap.com.br");
        Instant created = Instant.parse("2026-12-01T10:00:00Z");
        Instant updated = Instant.parse("2026-12-10T10:00:00Z");

        User user = User.reconstitute(id, "Ana", email, "$2a$10$hash", created, updated);

        assertThat(user.createdAt()).isEqualTo(created);
        assertThat(user.updatedAt()).isEqualTo(updated);
    }

    @Test
    void shouldRejectInvalidNameOrBlankPasswordHash() {
        UUID id = UUID.randomUUID();
        Email email = Email.of("ana@fiap.com.br");
        Instant now = Instant.now();

        assertThatThrownBy(() -> User.create(id, "A", email, "$2a$10$hash", now))
                .isInstanceOf(InvalidDomainInputException.class);
        assertThatThrownBy(() -> User.create(id, "   ", email, "$2a$10$hash", now))
                .isInstanceOf(InvalidDomainInputException.class);
        assertThatThrownBy(() -> User.create(id, "A".repeat(121), email, "$2a$10$hash", now))
                .isInstanceOf(InvalidDomainInputException.class);
        assertThatThrownBy(() -> User.create(id, "Ana Silva", email, " ", now))
                .isInstanceOf(InvalidDomainInputException.class);
    }
}
