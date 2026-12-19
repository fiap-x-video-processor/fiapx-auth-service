package com.fiapx.auth.infrastructure.config;

import com.fiapx.auth.application.port.AuthMetricsPort;
import com.fiapx.auth.application.port.ClockPort;
import com.fiapx.auth.application.port.IdGeneratorPort;
import com.fiapx.auth.application.port.JwksProviderPort;
import com.fiapx.auth.application.usecase.jwks.GetJwksUseCase;
import com.fiapx.auth.application.usecase.login.AuthenticateUserUseCase;
import com.fiapx.auth.application.usecase.register.RegisterUserUseCase;
import com.fiapx.auth.application.usecase.user.GetUserProfileUseCase;
import com.fiapx.auth.domain.gateway.PasswordHasher;
import com.fiapx.auth.domain.gateway.TokenService;
import com.fiapx.auth.domain.gateway.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.util.UUID;

/**
 * Wires pure application use cases and infrastructure ports into the Spring context.
 */
@Configuration
public class BeanConfiguration {

    @Bean
    public ClockPort clockPort() {
        return Instant::now;
    }

    @Bean
    public IdGeneratorPort idGeneratorPort() {
        return UUID::randomUUID;
    }

    @Bean
    public RegisterUserUseCase registerUserUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            IdGeneratorPort idGeneratorPort,
            ClockPort clockPort,
            AuthMetricsPort authMetricsPort) {
        return new RegisterUserUseCase(
                userRepository, passwordHasher, idGeneratorPort, clockPort, authMetricsPort);
    }

    @Bean
    public AuthenticateUserUseCase authenticateUserUseCase(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            TokenService tokenService,
            AuthMetricsPort authMetricsPort) {
        return new AuthenticateUserUseCase(
                userRepository, passwordHasher, tokenService, authMetricsPort);
    }

    @Bean
    public GetUserProfileUseCase getUserProfileUseCase(UserRepository userRepository) {
        return new GetUserProfileUseCase(userRepository);
    }

    @Bean
    public GetJwksUseCase getJwksUseCase(JwksProviderPort jwksProviderPort) {
        return new GetJwksUseCase(jwksProviderPort);
    }
}
