package com.fiapx.auth.infrastructure.security;

import com.fiapx.auth.domain.model.Email;
import com.fiapx.auth.domain.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class NimbusJwtTokenServiceAdapterTest {

    @Test
    void shouldIssueValidRs256JwtWithExpectedClaims() {
        RsaKeyProperties props = new RsaKeyProperties();
        props.setIssuer("fiapx-auth-service");
        props.setExpirationSeconds(3600L);
        props.setKeyId("key-1");

        RsaKeyProvider keyProvider = new RsaKeyProvider(props);
        Instant now = Instant.now();
        NimbusJwtTokenServiceAdapter tokenService =
                new NimbusJwtTokenServiceAdapter(keyProvider, props, () -> now);

        UUID userId = UUID.fromString("111e8400-e29b-41d4-a716-446655440001");
        User user = User.create(userId, "Ana Silva", Email.of("ana@fiap.com.br"), "$2a$12$hash", now);

        String token = tokenService.generateAccessToken(user);
        Jwt decoded = keyProvider.getJwtDecoder().decode(token);

        assertThat(tokenService.getExpirationSeconds()).isEqualTo(3600L);
        assertThat(decoded.getHeaders()).containsEntry("alg", "RS256").containsEntry("kid", "key-1");
        assertThat(decoded.getSubject()).isEqualTo(userId.toString());
        assertThat(decoded.getClaimAsString("email")).isEqualTo("ana@fiap.com.br");
        assertThat(decoded.getClaimAsString("name")).isEqualTo("Ana Silva");
        assertThat(decoded.getClaimAsString("iss")).isEqualTo("fiapx-auth-service");
    }
}
