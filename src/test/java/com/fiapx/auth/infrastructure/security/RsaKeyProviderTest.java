package com.fiapx.auth.infrastructure.security;

import org.junit.jupiter.api.Test;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RsaKeyProviderTest {

    @Test
    void shouldGenerateEphemeralKeyPairWhenPemNotConfigured() {
        RsaKeyProperties props = new RsaKeyProperties();
        props.setKeyId("ephemeral-kid");

        RsaKeyProvider provider = new RsaKeyProvider(props);
        Map<String, Object> jwks = provider.getJwkSet();

        assertThat(provider.getKeyId()).isEqualTo("ephemeral-kid");
        assertThat(jwks).containsKey("keys");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> keys = (List<Map<String, Object>>) jwks.get("keys");
        assertThat(keys).hasSize(1);
        assertThat(keys.get(0)).containsEntry("kty", "RSA").containsEntry("kid", "ephemeral-kid");
        assertThat(keys.get(0)).doesNotContainKey("d");
    }

    @Test
    void shouldLoadConfiguredPemKeyPair() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        KeyPair kp = generator.generateKeyPair();

        String publicPem = "-----BEGIN PUBLIC KEY-----\n"
                + Base64.getEncoder().encodeToString(kp.getPublic().getEncoded())
                + "\n-----END PUBLIC KEY-----";
        String privatePem = "-----BEGIN PRIVATE KEY-----\n"
                + Base64.getEncoder().encodeToString(kp.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----";

        RsaKeyProperties props = new RsaKeyProperties();
        props.setKeyId("pem-kid");
        props.setPublicKeyPem(publicPem);
        props.setPrivateKeyPem(privatePem);

        RsaKeyProvider provider = new RsaKeyProvider(props);
        assertThat(provider.getKeyId()).isEqualTo("pem-kid");
        assertThat(provider.getJwtEncoder()).isNotNull();
        assertThat(provider.getJwtDecoder()).isNotNull();
    }

    @Test
    void shouldFailWhenOnlyOnePemKeyIsProvided() {
        RsaKeyProperties props = new RsaKeyProperties();
        props.setPublicKeyPem("-----BEGIN PUBLIC KEY-----\nAAAA\n-----END PUBLIC KEY-----");

        assertThatThrownBy(() -> new RsaKeyProvider(props))
                .isInstanceOf(IllegalStateException.class);
    }
}
