package com.fiapx.auth.domain.model;

import com.fiapx.auth.domain.exception.InvalidDomainInputException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmailTest {

    @Test
    void shouldNormalizeAndAcceptValidEmail() {
        Email email = Email.of("  Ana.Silva@FIAP.com.BR  ");

        assertThat(email.value()).isEqualTo("ana.silva@fiap.com.br");
        assertThat(email.toString()).isEqualTo("ana.silva@fiap.com.br");
    }

    @Test
    void shouldSupportValueEquality() {
        Email first = Email.of("USER@fiap.com.br");
        Email second = Email.of("user@fiap.com.br");

        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "invalid-email", "missing-domain@", "@fiap.com", "user@domain"})
    void shouldRejectInvalidEmail(String raw) {
        assertThatThrownBy(() -> Email.of(raw))
                .isInstanceOf(InvalidDomainInputException.class);
    }

    @Test
    void shouldRejectEmailExceedingMaxLength() {
        String tooLong = "a".repeat(250) + "@fiap.com";
        assertThatThrownBy(() -> Email.of(tooLong))
                .isInstanceOf(InvalidDomainInputException.class);
    }
}
