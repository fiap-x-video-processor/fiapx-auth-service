package com.fiapx.auth.domain.gateway;

import com.fiapx.auth.domain.model.User;

/**
 * Port for generating signed access tokens for authenticated users.
 */
public interface TokenService {

    String generateAccessToken(User user);

    long getExpirationSeconds();
}
