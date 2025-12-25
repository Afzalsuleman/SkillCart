package com.skillcart.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka Server for service discovery and registration.
 * All microservices register with this server for dynamic service discovery.
 *
 * Key features:
 * - Service registration and discovery
 * - Health monitoring of registered services
 * - Load balancing metadata
 * - Service instance metadata
 * - Self-preservation mode for network partitions
 */
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServiceApplication.class, args);
    }
}
