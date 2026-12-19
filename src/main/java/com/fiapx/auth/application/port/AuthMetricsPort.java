package com.fiapx.auth.application.port;

/**
 * Port for recording authentication domain metrics without coupling to Micrometer.
 */
public interface AuthMetricsPort {

    AuthMetricsPort NO_OP = new AuthMetricsPort() {
        @Override
        public void recordRegistration() {
        }

        @Override
        public void recordLoginSuccess() {
        }

        @Override
        public void recordLoginFailure() {
        }
    };

    void recordRegistration();

    void recordLoginSuccess();

    void recordLoginFailure();
}
