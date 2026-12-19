package com.fiapx.auth.domain.model;

import com.fiapx.auth.domain.exception.InvalidDomainInputException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RawPasswordTest {

    @Test
    void shouldAcceptValidPassword() {
        RawPassword password = RawPassword.of("Senha123");

        assertThat(password.value()).isEqualTo("Senha123");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "Abc123", "abcdefgh", "12345678"})
    void shouldRejectWeakOrBlankPasswords(String raw) {
        assertThatThrownBy(() -> RawPassword.of(raw))
                .isInstanceOf(InvalidDomainInputException.class);
    }

    @Test
    void shouldRejectPasswordExceedingMaxLength() {
        String tooLong = "A1" + "a".repeat(100);
        assertThatThrownBy(() -> RawPassword.of(tooLong))
                .isInstanceOf(InvalidDomainInputException.class);
    }
}
