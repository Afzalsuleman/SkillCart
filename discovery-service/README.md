# Discovery Service

Eureka Server for service discovery and registration in SkillCart microservices platform.

## Overview

The Discovery Service acts as a service registry where all microservices register themselves. It enables dynamic service discovery, allowing services to find and communicate with each other without hardcoded URLs.

## Features

- Service registration and deregistration
- Health monitoring of registered services
- Service instance metadata management
- Self-preservation mode for network partitions
- Dashboard UI for monitoring registered services
- REST API for service queries

## Port

- **Default Port**: 8761

## How to Run

### Prerequisites

- Java 17
- Maven 3.9+

### Local Development

```bash
# Build the project
mvn clean install

# Run the service
mvn spring-boot:run

# Or run the JAR
java -jar target/discovery-service-1.0.0-SNAPSHOT.jar
```

### Using Docker

```bash
# Build Docker image
docker build -t skillcart/discovery-service:latest .

# Run container
docker run -p 8761:8761 skillcart/discovery-service:latest
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8761 |
| `EUREKA_SELF_PRESERVATION` | Enable self-preservation mode | false (dev) |
| `ZIPKIN_URL` | Zipkin tracing endpoint | http://localhost:9411 |

## Dashboard

Access the Eureka dashboard at: **http://localhost:8761**

The dashboard shows:
- All registered services
- Number of instances per service
- Service health status
- Instance metadata

## Client Registration

To register a microservice with Eureka, add the following to `application.yml`:

```yaml
eureka:
  client:
    serviceUrl:
      defaultZone: http://localhost:8761/eureka/
    register-with-eureka: true
    fetch-registry: true
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30
```

## REST API

### Get All Services
```bash
GET /eureka/apps
```

### Get Specific Service
```bash
GET /eureka/apps/{appName}
```

### Get Service Instance
```bash
GET /eureka/apps/{appName}/{instanceId}
```

## Self-Preservation Mode

Eureka's self-preservation mode protects against network partitions. When enabled:
- Eureka won't remove instances that haven't sent heartbeats
- Prevents mass de-registration during temporary network issues
- Recommended for production environments

**Configuration:**
```yaml
eureka:
  server:
    enable-self-preservation: true  # Enable in production
```

## Testing

```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify
```

## Monitoring

- **Health**: http://localhost:8761/actuator/health
- **Info**: http://localhost:8761/actuator/info
- **Metrics**: http://localhost:8761/actuator/metrics

## High Availability

For production, run multiple Eureka servers in peer-to-peer mode:

**Server 1 (application-peer1.yml):**
```yaml
eureka:
  instance:
    hostname: eureka-server-1
  client:
    serviceUrl:
      defaultZone: http://eureka-server-2:8761/eureka/,http://eureka-server-3:8761/eureka/
```

**Server 2 (application-peer2.yml):**
```yaml
eureka:
  instance:
    hostname: eureka-server-2
  client:
    serviceUrl:
      defaultZone: http://eureka-server-1:8761/eureka/,http://eureka-server-3:8761/eureka/
```

## Production Considerations

1. **High Availability**: Deploy 2-3 Eureka servers in peer mode
2. **Self-Preservation**: Enable in production
3. **Security**: Add authentication for Eureka dashboard and REST API
4. **Monitoring**: Integrate with Prometheus/Grafana
5. **DNS**: Use DNS-based service URLs instead of IPs

## Troubleshooting

### Services not appearing in registry
- Check if service has Eureka client dependency
- Verify `eureka.client.serviceUrl.defaultZone` is correct
- Check network connectivity to Eureka server

### Self-preservation mode triggered
- Normal during network issues or rolling deployments
- Wait for mode to clear automatically
- Manually disable if necessary (not recommended in production)

### High CPU usage
- Reduce `response-cache-update-interval-ms`
- Increase `eviction-interval-timer-in-ms`
- Reduce number of registered instances per service

## License

Copyright © 2024 SkillCart
