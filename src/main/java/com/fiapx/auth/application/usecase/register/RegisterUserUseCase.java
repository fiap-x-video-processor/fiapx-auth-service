package com.fiapx.auth.application.usecase.register;

import com.fiapx.auth.application.port.AuthMetricsPort;
import com.fiapx.auth.application.port.ClockPort;
import com.fiapx.auth.application.port.IdGeneratorPort;
import com.fiapx.auth.domain.exception.UserAlreadyExistsException;
import com.fiapx.auth.domain.gateway.PasswordHasher;
import com.fiapx.auth.domain.gateway.UserRepository;
import com.fiapx.auth.domain.model.Email;
import com.fiapx.auth.domain.model.RawPassword;
import com.fiapx.auth.domain.model.User;

import java.util.Objects;

/**
 * Registers a new user after enforcing email uniqueness and password policy.
 */
public class RegisterUserUseCase {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final IdGeneratorPort idGenerator;
    private final ClockPort clock;
    private final AuthMetricsPort authMetrics;

    public RegisterUserUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            IdGeneratorPort idGenerator,
            ClockPort clock) {
        this(userRepository, passwordHasher, idGenerator, clock, AuthMetricsPort.NO_OP);
    }

    public RegisterUserUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            IdGeneratorPort idGenerator,
            ClockPort clock,
            AuthMetricsPort authMetrics) {
        this.userRepository = Objects.requireNonNull(userRepository);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.idGenerator = Objects.requireNonNull(idGenerator);
        this.clock = Objects.requireNonNull(clock);
        this.authMetrics = Objects.requireNonNull(authMetrics);
    }

    public RegisterUserOutput execute(RegisterUserInput input) {
        Objects.requireNonNull(input, "RegisterUserInput must not be null");

        Email email = Email.of(input.email());
        RawPassword rawPassword = RawPassword.of(input.password());

        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException(email.value());
        }

        String passwordHash = passwordHasher.hash(rawPassword);
        User user = User.create(
                idGenerator.generate(),
                input.name(),
                email,
                passwordHash,
                clock.now());

        User saved = userRepository.save(user);
        authMetrics.recordRegistration();
        return new RegisterUserOutput(
                saved.id(),
                saved.name(),
                saved.email().value(),
                saved.createdAt());
    }
}
