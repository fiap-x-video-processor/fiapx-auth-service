package com.fiapx.auth.infrastructure.security;

import com.fiapx.auth.application.port.JwksProviderPort;
import com.nimbusds.jose.KeySourceException;
import com.nimbusds.jose.jwk.JWK;
import com.nimbusds.jose.jwk.JWKSelector;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.KeyUse;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Map;

/**
 * Manages the RSA keypair used for signing JWTs (RS256) and publishing the public JWKS.
 */
@Component
public class RsaKeyProvider implements JwksProviderPort {

    private static final Logger log = LoggerFactory.getLogger(RsaKeyProvider.class);
    private static final int RSA_KEY_SIZE = 2048;

    private final RSAKey rsaKey;
    private final JWKSet publicJwkSet;
    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;

    public RsaKeyProvider(RsaKeyProperties properties) {
        KeyPair keyPair = loadOrGenerateKeyPair(properties);
        RSAPublicKey publicKey = (RSAPublicKey) keyPair.getPublic();
        RSAPrivateKey privateKey = (RSAPrivateKey) keyPair.getPrivate();

        this.rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyUse(KeyUse.SIGNATURE)
                .keyID(properties.getKeyId())
                .build();

        this.publicJwkSet = new JWKSet(this.rsaKey.toPublicJWK());

        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(this.rsaKey));
        this.jwtEncoder = new NimbusJwtEncoder(jwkSource);
        this.jwtDecoder = NimbusJwtDecoder.withPublicKey(publicKey).build();
    }

    private KeyPair loadOrGenerateKeyPair(RsaKeyProperties properties) {
        boolean hasPrivate = properties.getPrivateKeyPem() != null && !properties.getPrivateKeyPem().isBlank();
        boolean hasPublic = properties.getPublicKeyPem() != null && !properties.getPublicKeyPem().isBlank();

        if (hasPrivate && hasPublic) {
            log.info("Loading configured RSA keypair with keyId={}", properties.getKeyId());
            return new KeyPair(
                    parsePublicKey(properties.getPublicKeyPem()),
                    parsePrivateKey(properties.getPrivateKeyPem()));
        }

        if (hasPrivate ^ hasPublic) {
            throw new IllegalStateException(
                    "Both fiapx.security.jwt.private-key-pem and public-key-pem must be configured together");
        }

        log.warn("No RSA PEM keys configured; generating ephemeral 2048-bit RSA keypair (suitable for local/dev only)");
        return generateRsaKeyPair();
    }

    private static KeyPair generateRsaKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(RSA_KEY_SIZE);
            return generator.generateKeyPair();
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate RSA keypair", ex);
        }
    }

    private static RSAPublicKey parsePublicKey(String pem) {
        try {
            byte[] decoded = decodePem(pem, "PUBLIC KEY");
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return (RSAPublicKey) keyFactory.generatePublic(new X509EncodedKeySpec(decoded));
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to parse RSA public key PEM", ex);
        }
    }

    private static RSAPrivateKey parsePrivateKey(String pem) {
        try {
            byte[] decoded = decodePem(pem, "PRIVATE KEY");
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return (RSAPrivateKey) keyFactory.generatePrivate(new PKCS8EncodedKeySpec(decoded));
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to parse RSA private key PEM", ex);
        }
    }

    private static byte[] decodePem(String pem, String type) {
        String normalized = pem
                .replace("\\n", "\n")
                .replace("-----BEGIN " + type + "-----", "")
                .replace("-----END " + type + "-----", "")
                .replaceAll("\\s+", "");
        return Base64.getDecoder().decode(normalized);
    }

    @Override
    public Map<String, Object> getJwkSet() {
        return publicJwkSet.toJSONObject();
    }

    public String getKeyId() {
        return rsaKey.getKeyID();
    }

    public JwtEncoder getJwtEncoder() {
        return jwtEncoder;
    }

    public JwtDecoder getJwtDecoder() {
        return jwtDecoder;
    }

    public List<JWK> selectPublicKeys(JWKSelector selector) throws KeySourceException {
        return selector.select(publicJwkSet);
    }
}
