# API Gateway

Spring Cloud Gateway acting as the single entry point for all SkillCart microservices.

## Overview

The API Gateway routes requests to appropriate microservices, handles authentication, rate limiting, and provides cross-cutting concerns like logging and monitoring.

## Features

- Request routing to microservices via service discovery
- JWT authentication and authorization
- Rate limiting per user and endpoint
- Circuit breaker for resilience
- Request/response correlation ID tracking
- CORS configuration for web/mobile clients
- Load balancing
- Request/response logging
- Retry mechanism for failed requests

## Port

- **Default Port**: 8080

## Routes

All routes are prefixed with `/api`:

| Path | Target Service | Description |
|------|----------------|-------------|
| `/api/auth/**` | auth-service | Authentication endpoints |
| `/api/users/**` | user-service | User management |
| `/api/workers/**` | worker-service | Worker management |
| `/api/services/**` | service-catalog | Service catalog |
| `/api/pricing/**` | pricing-service | Pricing calculations |
| `/api/jobs/**` | job-service | Job management |
| `/api/payments/**` | payment-service | Payment processing |
| `/api/notifications/**` | notification-service | Notifications |
| `/api/ratings/**` | rating-service | Ratings and reviews |
| `/api/disputes/**` | dispute-service | Dispute management |
| `/api/admin/**` | admin-service | Admin operations |

## Authentication

### Public Endpoints (No Authentication Required)
- `/api/auth/**` - Authentication endpoints
- `/actuator/**` - Health and monitoring endpoints

### Protected Endpoints (Authentication Required)
All other endpoints require a valid JWT token in the `Authorization` header:

```
Authorization: Bearer <jwt-token>
```

### JWT Token Structure

The gateway validates JWT tokens and extracts user information. After successful validation, it adds the following headers for downstream services:

- `X-User-ID`: User identifier
- `X-User-Role`: User role (CUSTOMER, WORKER, ADMIN)
- `X-Correlation-ID`: Request correlation ID

## Rate Limiting

Rate limiting is enforced using Redis:

- **Per User**: 100 requests per minute
- **Burst Capacity**: 200 requests

Rate limits are applied per user (based on `X-User-ID` header) or per IP address for unauthenticated requests.

## Circuit Breaker

Each route has a circuit breaker configured with Resilience4j:

- **Sliding Window Size**: 10 requests
- **Failure Rate Threshold**: 50%
- **Wait Duration in Open State**: 30 seconds
- **Timeout**: 3 seconds per request

## How to Run

### Prerequisites

- Java 17
- Maven 3.9+
- Redis (for rate limiting)
- Eureka Server (for service discovery)

### Local Development

```bash
# Build the project
mvn clean install

# Run the service
mvn spring-boot:run

# Or run the JAR
java -jar target/api-gateway-1.0.0-SNAPSHOT.jar
```

### Using Docker

```bash
# Build Docker image
docker build -t skillcart/api-gateway:latest .

# Run container
docker run -p 8080:8080 \
  -e REDIS_HOST=redis \
  -e EUREKA_SERVER=http://discovery-service:8761/eureka/ \
  -e JWT_SECRET=your-secret-key \
  skillcart/api-gateway:latest
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8080 |
| `REDIS_HOST` | Redis host for rate limiting | localhost |
| `REDIS_PORT` | Redis port | 6379 |
| `EUREKA_SERVER` | Eureka server URL | http://localhost:8761/eureka/ |
| `JWT_SECRET` | JWT signing secret (256+ bits) | (must be set) |
| `ZIPKIN_URL` | Zipkin tracing endpoint | http://localhost:9411 |

## Testing

```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify
```

### Manual Testing

```bash
# Health check
curl http://localhost:8080/actuator/health

# List all routes
curl http://localhost:8080/actuator/gateway/routes

# Test public endpoint (no auth)
curl http://localhost:8080/api/auth/login

# Test protected endpoint (with auth)
curl -H "Authorization: Bearer <token>" \
     http://localhost:8080/api/users/me
```

## Monitoring

- **Health**: http://localhost:8080/actuator/health
- **Routes**: http://localhost:8080/actuator/gateway/routes
- **Metrics**: http://localhost:8080/actuator/metrics
- **Prometheus**: http://localhost:8080/actuator/prometheus

## CORS Configuration

CORS is configured to allow:
- **Origins**: All origins (configure for production)
- **Methods**: GET, POST, PUT, DELETE, PATCH, OPTIONS
- **Headers**: Authorization, Content-Type, X-Correlation-ID
- **Credentials**: Enabled
- **Max Age**: 1 hour

## Filters

### Global Filters
1. **CorrelationIdFilter**: Adds correlation ID to all requests
2. **JwtAuthenticationFilter**: Validates JWT tokens and extracts user info

### Route-Specific Filters
- **StripPrefix**: Removes `/api` prefix before forwarding
- **CircuitBreaker**: Protects against cascading failures
- **Retry**: Retries failed requests (3 attempts)
- **RequestRateLimiter**: Enforces rate limits

## Production Considerations

1. **JWT Secret**: Use strong, random secret (256+ bits)
2. **CORS**: Configure specific allowed origins
3. **Rate Limiting**: Adjust limits based on traffic patterns
4. **Circuit Breakers**: Fine-tune thresholds per service
5. **Redis**: Use Redis Cluster for high availability
6. **Load Balancing**: Deploy multiple gateway instances
7. **Monitoring**: Integrate with Prometheus/Grafana
8. **Logging**: Use centralized logging (ELK Stack)

## Troubleshooting

### 503 Service Unavailable
- Check if target service is registered in Eureka
- Verify service discovery is working
- Check circuit breaker status

### 429 Too Many Requests
- Rate limit exceeded
- Check Redis connectivity
- Verify user ID extraction

### 401 Unauthorized
- JWT token missing or invalid
- Token expired
- Check JWT secret configuration

### High Latency
- Check timeout configurations
- Monitor circuit breaker metrics
- Verify downstream service performance

## License

Copyright © 2024 SkillCart
