package com.fiapx.auth.application.usecase.login;

import com.fiapx.auth.application.port.AuthMetricsPort;
import com.fiapx.auth.domain.exception.InvalidCredentialsException;
import com.fiapx.auth.domain.gateway.PasswordHasher;
import com.fiapx.auth.domain.gateway.TokenService;
import com.fiapx.auth.domain.gateway.UserRepository;
import com.fiapx.auth.domain.model.Email;
import com.fiapx.auth.domain.model.User;

import java.util.Objects;

/**
 * Authenticates user credentials and issues a signed RS256 JWT access token.
 */
public class AuthenticateUserUseCase {

    private static final String TOKEN_TYPE_BEARER = "Bearer";

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TokenService tokenService;
    private final AuthMetricsPort authMetrics;

    public AuthenticateUserUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenService tokenService) {
        this(userRepository, passwordHasher, tokenService, AuthMetricsPort.NO_OP);
    }

    public AuthenticateUserUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenService tokenService,
            AuthMetricsPort authMetrics) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.tokenService = Objects.requireNonNull(tokenService);
        this.authMetrics = Objects.requireNonNull(authMetrics);
    }

    public AuthenticateUserOutput execute(AuthenticateUserInput input) {
        Objects.requireNonNull(input, "AuthenticateUserInput must not be null");

        if (input.password() == null || input.password().isBlank()) {
            authMetrics.recordLoginFailure();
            throw new InvalidCredentialsException();
        }

        Email email = Email.of(input.email());
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    authMetrics.recordLoginFailure();
                    return new InvalidCredentialsException();
                });

        if (!passwordHasher.matches(input.password(), user.passwordHash())) {
            authMetrics.recordLoginFailure();
            throw new InvalidCredentialsException();
        }

        String accessToken = tokenService.generateAccessToken(user);
        authMetrics.recordLoginSuccess();
        return new AuthenticateUserOutput(
                accessToken,
                TOKEN_TYPE_BEARER,
                tokenService.getExpirationSeconds(),
                user.id(),
                user.name(),
                user.email().value());
    }
}
