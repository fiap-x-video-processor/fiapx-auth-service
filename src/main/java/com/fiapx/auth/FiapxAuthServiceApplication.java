package com.fiapx.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the FIAP X Authentication &amp; Identity microservice.
 */
@SpringBootApplication
public class FiapxAuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FiapxAuthServiceApplication.class, args);
    }
}
