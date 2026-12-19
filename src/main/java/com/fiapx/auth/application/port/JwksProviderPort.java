package com.fiapx.auth.application.port;

import java.util.Map;

/**
 * Port exposing the JSON Web Key Set (JWKS) public key metadata.
 */
public interface JwksProviderPort {

    Map<String, Object> getJwkSet();
}
