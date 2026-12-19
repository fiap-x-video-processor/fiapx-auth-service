package com.fiapx.auth.application.usecase.user;

import com.fiapx.auth.domain.exception.UserNotFoundException;
import com.fiapx.auth.domain.gateway.UserRepository;
import com.fiapx.auth.domain.model.User;

import java.util.Objects;
import java.util.UUID;

/**
 * Retrieves the profile of a registered user by ID.
 */
public class GetUserProfileUseCase {

    private final UserRepository userRepository;

    public GetUserProfileUseCase(UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository);
    }

    public GetUserProfileOutput execute(UUID userId) {
        Objects.requireNonNull(userId, "userId must not be null");

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        return new GetUserProfileOutput(
                user.id(),
                user.name(),
                user.email().value(),
                user.createdAt());
    }
}
