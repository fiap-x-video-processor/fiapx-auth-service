package com.fiapx.auth.application.usecase.login;

import com.fiapx.auth.application.port.AuthMetricsPort;
import com.fiapx.auth.domain.exception.InvalidCredentialsException;
import com.fiapx.auth.domain.gateway.PasswordHasher;
import com.fiapx.auth.domain.gateway.TokenService;
import com.fiapx.auth.domain.gateway.UserRepository;
import com.fiapx.auth.domain.model.Email;
import com.fiapx.auth.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticateUserUseCaseTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordHasher passwordHasher;
    @Mock
    private TokenService tokenService;
    @Mock
    private AuthMetricsPort authMetrics;

    private AuthenticateUserUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AuthenticateUserUseCase(userRepository, passwordHasher, tokenService, authMetrics);
    }

    @Test
    void shouldAuthenticateValidCredentialsAndReturnToken() {
        UUID userId = UUID.fromString("111e8400-e29b-41d4-a716-446655440001");
        User user = User.create(userId, "Ana Silva", Email.of("ana@fiap.com.br"), "$2a$12$hash", Instant.now());

        when(userRepository.findByEmail(Email.of("ana@fiap.com.br"))).thenReturn(Optional.of(user));
        when(passwordHasher.matches("Senha123", "$2a$12$hash")).thenReturn(true);
        when(tokenService.generateAccessToken(user)).thenReturn("jwt-rs256-token");
        when(tokenService.getExpirationSeconds()).thenReturn(3600L);

        AuthenticateUserOutput output = useCase.execute(
                new AuthenticateUserInput("ANA@fiap.com.br", "Senha123"));

        assertThat(output.accessToken()).isEqualTo("jwt-rs256-token");
        assertThat(output.tokenType()).isEqualTo("Bearer");
        assertThat(output.expiresIn()).isEqualTo(3600L);
        assertThat(output.userId()).isEqualTo(userId);
        assertThat(output.name()).isEqualTo("Ana Silva");
        assertThat(output.email()).isEqualTo("ana@fiap.com.br");
        verify(authMetrics).recordLoginSuccess();
    }

    @Test
    void shouldFailWhenUserNotFound() {
        when(userRepository.findByEmail(Email.of("unknown@fiap.com.br"))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.execute(
                new AuthenticateUserInput("unknown@fiap.com.br", "Senha123")))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(tokenService, never()).generateAccessToken(any());
        verify(authMetrics).recordLoginFailure();
    }

    @Test
    void shouldFailWhenPasswordDoesNotMatch() {
        User user = User.create(UUID.randomUUID(), "Ana", Email.of("ana@fiap.com.br"), "$2a$12$hash", Instant.now());
        when(userRepository.findByEmail(Email.of("ana@fiap.com.br"))).thenReturn(Optional.of(user));
        when(passwordHasher.matches("Wrong123", "$2a$12$hash")).thenReturn(false);

        assertThatThrownBy(() -> useCase.execute(
                new AuthenticateUserInput("ana@fiap.com.br", "Wrong123")))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(tokenService, never()).generateAccessToken(any());
        verify(authMetrics).recordLoginFailure();
    }

    @Test
    void shouldFailWhenPasswordIsBlank() {
        assertThatThrownBy(() -> useCase.execute(
                new AuthenticateUserInput("ana@fiap.com.br", "   ")))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(userRepository, never()).findByEmail(any());
        verify(authMetrics).recordLoginFailure();
    }
}
