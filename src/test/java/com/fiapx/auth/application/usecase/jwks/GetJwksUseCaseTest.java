package com.fiapx.auth.application.usecase.jwks;

import com.fiapx.auth.application.port.JwksProviderPort;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class GetJwksUseCaseTest {

    @Test
    void shouldReturnJwkSetFromProvider() {
        Map<String, Object> expected = Map.of("keys", List.of(Map.of("kty", "RSA", "kid", "key-1")));
        JwksProviderPort provider = () -> expected;

        GetJwksUseCase useCase = new GetJwksUseCase(provider);

        assertThat(useCase.execute()).isEqualTo(expected);
    }
}
