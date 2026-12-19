package com.fiapx.auth.infrastructure.security;

import com.fiapx.auth.domain.model.RawPassword;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BCryptPasswordHasherAdapterTest {

    @Test
    void shouldHashAndMatchPassword() {
        BCryptPasswordHasherAdapter hasher = new BCryptPasswordHasherAdapter(10);

        String hash = hasher.hash(RawPassword.of("Senha123"));

        assertThat(hash).startsWith("$2a$10$");
        assertThat(hasher.matches("Senha123", hash)).isTrue();
        assertThat(hasher.matches("Other123", hash)).isFalse();
    }

    @Test
    void shouldRejectStrengthBelowMinimum() {
        assertThatThrownBy(() -> new BCryptPasswordHasherAdapter(9))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
