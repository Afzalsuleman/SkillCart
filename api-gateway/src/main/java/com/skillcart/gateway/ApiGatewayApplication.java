package com.skillcart.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Spring Cloud Gateway for routing and filtering HTTP requests.
 * Acts as the single entry point for all client requests to microservices.
 *
 * Key features:
 * - Request routing to appropriate microservices
 * - JWT authentication and authorization
 * - Rate limiting per user and endpoint
 * - Request/response logging with correlation IDs
 * - Circuit breaker for resilience
 * - CORS configuration
 * - Load balancing via service discovery
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
