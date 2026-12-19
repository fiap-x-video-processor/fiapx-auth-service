package com.fiapx.auth.application.port;

import java.util.UUID;

/**
 * Port abstracting UUID generation for deterministic testing.
 */
public interface IdGeneratorPort {

    UUID generate();
}
