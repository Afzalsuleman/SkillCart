package com.skillcart.config;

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
 * Integration tests for Config Service.
 * Tests config server functionality and endpoint availability.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("Config Service Integration Tests")
class ConfigServiceApplicationTest {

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
    @DisplayName("Should have config server bean")
    void shouldHaveConfigServerBean() {
        assertTrue(context.containsBean("configServiceApplication"));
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
}
