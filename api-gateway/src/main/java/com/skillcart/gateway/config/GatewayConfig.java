package com.skillcart.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gateway configuration for routing requests to microservices.
 * Uses service discovery (Eureka) for dynamic routing.
 */
@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // Auth Service Routes
                .route("auth-service", r -> r
                        .path("/api/auth/**")
                        .filters(f -> f
                                .stripPrefix(1)  // Remove /api prefix
                                .circuitBreaker(config -> config
                                        .setName("authServiceCircuitBreaker")
                                        .setFallbackUri("forward:/fallback/auth"))
                                .retry(config -> config
                                        .setRetries(3)
                                        .setStatuses(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE)))
                        .uri("lb://auth-service"))

                // User Service Routes
                .route("user-service", r -> r
                        .path("/api/users/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver()))
                                .circuitBreaker(config -> config
                                        .setName("userServiceCircuitBreaker")))
                        .uri("lb://user-service"))

                // Worker Service Routes
                .route("worker-service", r -> r
                        .path("/api/workers/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("workerServiceCircuitBreaker")))
                        .uri("lb://worker-service"))

                // Service Catalog Routes
                .route("service-catalog", r -> r
                        .path("/api/services/**", "/api/categories/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("catalogCircuitBreaker")))
                        .uri("lb://service-catalog"))

                // Pricing Service Routes
                .route("pricing-service", r -> r
                        .path("/api/pricing/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("pricingServiceCircuitBreaker")))
                        .uri("lb://pricing-service"))

                // Job Service Routes
                .route("job-service", r -> r
                        .path("/api/jobs/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .requestRateLimiter(config -> config
                                        .setRateLimiter(redisRateLimiter())
                                        .setKeyResolver(userKeyResolver()))
                                .circuitBreaker(config -> config
                                        .setName("jobServiceCircuitBreaker")))
                        .uri("lb://job-service"))

                // Payment Service Routes
                .route("payment-service", r -> r
                        .path("/api/payments/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("paymentServiceCircuitBreaker")))
                        .uri("lb://payment-service"))

                // Notification Service Routes
                .route("notification-service", r -> r
                        .path("/api/notifications/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("notificationServiceCircuitBreaker")))
                        .uri("lb://notification-service"))

                // Rating Service Routes
                .route("rating-service", r -> r
                        .path("/api/ratings/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("ratingServiceCircuitBreaker")))
                        .uri("lb://rating-service"))

                // Dispute Service Routes
                .route("dispute-service", r -> r
                        .path("/api/disputes/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("disputeServiceCircuitBreaker")))
                        .uri("lb://dispute-service"))

                // Admin Service Routes
                .route("admin-service", r -> r
                        .path("/api/admin/**")
                        .filters(f -> f
                                .stripPrefix(1)
                                .circuitBreaker(config -> config
                                        .setName("adminServiceCircuitBreaker")))
                        .uri("lb://admin-service"))

                .build();
    }

    @Bean
    public org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter redisRateLimiter() {
        return new org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter(
                100,  // replenishRate: tokens per second
                200   // burstCapacity: maximum tokens
        );
    }

    @Bean
    public org.springframework.cloud.gateway.filter.ratelimit.KeyResolver userKeyResolver() {
        return exchange -> reactor.core.publisher.Mono.just(
                exchange.getRequest().getHeaders().getFirst("X-User-ID") != null
                        ? exchange.getRequest().getHeaders().getFirst("X-User-ID")
                        : exchange.getRequest().getRemoteAddress().getAddress().getHostAddress()
        );
    }
}
