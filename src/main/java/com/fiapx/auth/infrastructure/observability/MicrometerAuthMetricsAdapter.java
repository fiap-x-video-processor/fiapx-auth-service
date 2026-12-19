package com.fiapx.auth.infrastructure.observability;

import com.fiapx.auth.application.port.AuthMetricsPort;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/**
 * Micrometer-backed implementation of {@link AuthMetricsPort} for Prometheus observability.
 */
@Component
public class MicrometerAuthMetricsAdapter implements AuthMetricsPort {

    private final Counter registrationsCounter;
    private final Counter loginSuccessCounter;
    private final Counter loginFailureCounter;

    public MicrometerAuthMetricsAdapter(MeterRegistry meterRegistry) {
        this.registrationsCounter = Counter.builder("fiapx_auth_registrations_total")
                .description("Total number of registered users")
                .register(meterRegistry);
        this.loginSuccessCounter = Counter.builder("fiapx_auth_logins_total")
                .tag("outcome", "success")
                .description("Total number of authentication attempts")
                .register(meterRegistry);
        this.loginFailureCounter = Counter.builder("fiapx_auth_logins_total")
                .tag("outcome", "failure")
                .description("Total number of authentication attempts")
                .register(meterRegistry);
    }

    @Override
    public void recordRegistration() {
        registrationsCounter.increment();
    }

    @Override
    public void recordLoginSuccess() {
        loginSuccessCounter.increment();
    }

    @Override
    public void recordLoginFailure() {
        loginFailureCounter.increment();
    }
}
