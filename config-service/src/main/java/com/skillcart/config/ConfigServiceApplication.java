package com.skillcart.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

/**
 * Spring Cloud Config Server for centralized configuration management.
 * Serves configuration files from a Git repository to all microservices.
 *
 * Key features:
 * - Centralized configuration management
 * - Environment-specific profiles (dev, staging, prod)
 * - Configuration encryption support
 * - Git-backed configuration storage
 * - Real-time configuration updates
 */
@SpringBootApplication
@EnableConfigServer
public class ConfigServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ConfigServiceApplication.class, args);
    }
}
