package com.fiapx.auth.application.usecase.register;

import com.fiapx.auth.application.port.AuthMetricsPort;
import com.fiapx.auth.application.port.ClockPort;
import com.fiapx.auth.application.port.IdGeneratorPort;
import com.fiapx.auth.domain.exception.InvalidDomainInputException;
import com.fiapx.auth.domain.exception.UserAlreadyExistsException;
import com.fiapx.auth.domain.gateway.PasswordHasher;
import com.fiapx.auth.domain.gateway.UserRepository;
import com.fiapx.auth.domain.model.Email;
import com.fiapx.auth.domain.model.RawPassword;
import com.fiapx.auth.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterUserUseCaseTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordHasher passwordHasher;
    @Mock
    private IdGeneratorPort idGenerator;
    @Mock
    private ClockPort clock;
    @Mock
    private AuthMetricsPort authMetrics;

    private RegisterUserUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegisterUserUseCase(userRepository, passwordHasher, idGenerator, clock, authMetrics);
    }

    @Test
    void shouldRegisterNewUserSuccessfully() {
        UUID generatedId = UUID.fromString("111e8400-e29b-41d4-a716-446655440001");
        Instant now = Instant.parse("2026-12-13T15:00:00Z");

        when(userRepository.existsByEmail(Email.of("ana@fiap.com.br"))).thenReturn(false);
        when(passwordHasher.hash(any(RawPassword.class))).thenReturn("$2a$12$hashed");
        when(idGenerator.generate()).thenReturn(generatedId);
        when(clock.now()).thenReturn(now);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        RegisterUserOutput output = useCase.execute(
                new RegisterUserInput("Ana Silva", "  ANA@fiap.com.br ", "Senha123"));

        assertThat(output.id()).isEqualTo(generatedId);
        assertThat(output.name()).isEqualTo("Ana Silva");
        assertThat(output.email()).isEqualTo("ana@fiap.com.br");
        assertThat(output.createdAt()).isEqualTo(now);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().passwordHash()).isEqualTo("$2a$12$hashed");
        verify(authMetrics).recordRegistration();
    }

    @Test
    void shouldThrowConflictWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail(Email.of("ana@fiap.com.br"))).thenReturn(true);

        assertThatThrownBy(() -> useCase.execute(
                new RegisterUserInput("Ana Silva", "ana@fiap.com.br", "Senha123")))
                .isInstanceOf(UserAlreadyExistsException.class);

        verify(passwordHasher, never()).hash(any());
        verify(userRepository, never()).save(any());
        verify(authMetrics, never()).recordRegistration();
    }

    @Test
    void shouldRejectInvalidPasswordBeforeCheckingRepository() {
        assertThatThrownBy(() -> useCase.execute(
                new RegisterUserInput("Ana Silva", "ana@fiap.com.br", "weak")))
                .isInstanceOf(InvalidDomainInputException.class);

        verify(userRepository, never()).existsByEmail(any());
        verify(userRepository, never()).save(any());
    }
}
