package com.skillcart.discovery;

import com.netflix.discovery.shared.Application;
import com.netflix.eureka.EurekaServerContextHolder;
import com.netflix.eureka.registry.PeerAwareInstanceRegistry;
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
 * Integration tests for Discovery Service (Eureka Server).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("Discovery Service Integration Tests")
class DiscoveryServiceApplicationTest {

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
    @DisplayName("Should have eureka server context")
    void shouldHaveEurekaServerContext() {
        assertNotNull(EurekaServerContextHolder.getInstance());
    }

    @Test
    @DisplayName("Eureka dashboard should be accessible")
    void eurekaDashboardShouldBeAccessible() {
        ResponseEntity<String> response = restTemplate.getForEntity("/", String.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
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
    @DisplayName("Should have instance registry bean")
    void shouldHaveInstanceRegistryBean() {
        PeerAwareInstanceRegistry registry = context.getBean(PeerAwareInstanceRegistry.class);
        assertNotNull(registry);
    }
}
