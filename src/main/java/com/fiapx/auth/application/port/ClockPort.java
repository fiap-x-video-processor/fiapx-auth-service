package com.fiapx.auth.application.port;

import java.time.Instant;

/**
 * Port abstracting the system clock for deterministic testing.
 */
public interface ClockPort {

    Instant now();
}
