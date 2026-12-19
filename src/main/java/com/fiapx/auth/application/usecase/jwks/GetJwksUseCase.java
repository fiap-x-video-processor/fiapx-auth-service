package com.fiapx.auth.application.usecase.jwks;

import com.fiapx.auth.application.port.JwksProviderPort;

import java.util.Map;
import java.util.Objects;

/**
 * Exposes the public RSA keys in JWKS format for downstream token verification.
 */
public class GetJwksUseCase {

    private final JwksProviderPort jwksProvider;

    public GetJwksUseCase(JwksProviderPort jwksProvider) {
        this.jwksProvider = Objects.requireNonNull(jwksProvider);
    }

    public Map<String, Object> execute() {
        return jwksProvider.getJwkSet();
    }
}
