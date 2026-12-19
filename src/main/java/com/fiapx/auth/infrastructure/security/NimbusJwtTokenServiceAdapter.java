package com.fiapx.auth.infrastructure.security;

import com.fiapx.auth.application.port.ClockPort;
import com.fiapx.auth.domain.gateway.TokenService;
import com.fiapx.auth.domain.model.User;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;

/**
 * Signs RS256 JWT access tokens with {@code sub}, {@code email}, {@code name}, and {@code iss} claims.
 */
@Component
public class NimbusJwtTokenServiceAdapter implements TokenService {

    private final RsaKeyProvider rsaKeyProvider;
    private final RsaKeyProperties properties;
    private final ClockPort clock;

    public NimbusJwtTokenServiceAdapter(
            RsaKeyProvider rsaKeyProvider,
            RsaKeyProperties properties,
            ClockPort clock) {
        this.rsaKeyProvider = rsaKeyProvider;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public String generateAccessToken(User user) {
        Instant now = clock.now();
        Instant expiresAt = now.plusSeconds(properties.getExpirationSeconds());

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256)
                .keyId(rsaKeyProvider.getKeyId())
                .type("JWT")
                .build();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(properties.getIssuer())
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(user.id().toString())
                .claim("email", user.email().value())
                .claim("name", user.name())
                .build();

        return rsaKeyProvider.getJwtEncoder()
                .encode(JwtEncoderParameters.from(header, claims))
                .getTokenValue();
    }

    @Override
    public long getExpirationSeconds() {
        return properties.getExpirationSeconds();
    }
}
