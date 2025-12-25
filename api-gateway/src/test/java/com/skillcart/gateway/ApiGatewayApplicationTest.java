package com.skillcart.gateway;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for API Gateway.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("API Gateway Integration Tests")
class ApiGatewayApplicationTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("Should load application context successfully")
    void contextLoads() {
        assertNotNull(context);
    }

    @Test
    @DisplayName("Actuator health endpoint should be accessible")
    void healthEndpointShouldBeAccessible() {
        ResponseEntity<String> response = restTemplate
                .getForEntity("/actuator/health", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains("UP") || response.getBody().contains("status"));
    }

    @Test
    @DisplayName("Gateway routes endpoint should be accessible")
    void gatewayRoutesEndpointShouldBeAccessible() {
        ResponseEntity<String> response = restTemplate
                .getForEntity("/actuator/gateway/routes", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    @DisplayName("Should add correlation ID to response")
    void shouldAddCorrelationIdToResponse() {
        ResponseEntity<String> response = restTemplate
                .getForEntity("/actuator/health", String.class);

        assertTrue(response.getHeaders().containsKey("X-Correlation-ID"));
    }
}
