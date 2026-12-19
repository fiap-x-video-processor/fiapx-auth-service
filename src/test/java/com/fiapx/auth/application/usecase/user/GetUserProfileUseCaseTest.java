package com.fiapx.auth.application.usecase.user;

import com.fiapx.auth.domain.exception.UserNotFoundException;
import com.fiapx.auth.domain.gateway.UserRepository;
import com.fiapx.auth.domain.model.Email;
import com.fiapx.auth.domain.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetUserProfileUseCaseTest {

    @Mock
    private UserRepository userRepository;

    @Test
    void shouldReturnUserProfileWhenFound() {
        UUID userId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-12-13T10:00:00Z");
        User user = User.create(userId, "Ana Silva", Email.of("ana@fiap.com.br"), "$2a$12$hash", createdAt);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        GetUserProfileUseCase useCase = new GetUserProfileUseCase(userRepository);
        GetUserProfileOutput output = useCase.execute(userId);

        assertThat(output.id()).isEqualTo(userId);
        assertThat(output.name()).isEqualTo("Ana Silva");
        assertThat(output.email()).isEqualTo("ana@fiap.com.br");
        assertThat(output.createdAt()).isEqualTo(createdAt);
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        GetUserProfileUseCase useCase = new GetUserProfileUseCase(userRepository);
        assertThatThrownBy(() -> useCase.execute(userId))
                .isInstanceOf(UserNotFoundException.class);
    }
}
