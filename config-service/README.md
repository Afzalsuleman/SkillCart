# Config Service

Spring Cloud Config Server for centralized configuration management in SkillCart microservices platform.

## Overview

The Config Service provides centralized configuration management for all microservices in the SkillCart platform. It stores configuration in a Git repository and serves it to client services based on their application name and active profile.

## Features

- Centralized configuration management
- Git-backed configuration storage
- Environment-specific profiles (dev, staging, prod)
- Configuration encryption support
- Real-time configuration updates
- Basic authentication for security
- Health monitoring via Spring Actuator

## Port

- **Default Port**: 8888

## Configuration Structure

```
config-repo/
├── application.yml           # Common configuration for all services
├── application-dev.yml       # Development environment
├── application-staging.yml   # Staging environment
└── application-prod.yml      # Production environment
```

## How to Run

### Prerequisites

- Java 17
- Maven 3.9+
- Git repository for configurations

### Local Development

```bash
# Build the project
mvn clean install

# Run the service
mvn spring-boot:run

# Or run the JAR
java -jar target/config-service-1.0.0-SNAPSHOT.jar
```

### Using Docker

```bash
# Build Docker image
docker build -t skillcart/config-service:latest .

# Run container
docker run -p 8888:8888 \
  -e CONFIG_SERVER_USERNAME=admin \
  -e CONFIG_SERVER_PASSWORD=secret \
  skillcart/config-service:latest
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8888 |
| `CONFIG_SERVER_USERNAME` | Basic auth username | config-admin |
| `CONFIG_SERVER_PASSWORD` | Basic auth password | config-secret |
| `CONFIG_REPO_URI` | Git repository URI | file://config-repo |
| `ZIPKIN_URL` | Zipkin tracing endpoint | http://localhost:9411 |

## API Endpoints

### Health Check
```bash
GET /actuator/health
```

### Get Configuration
```bash
# Get config for a service
GET /{application}/{profile}
GET /{application}/{profile}/{label}

# Example
GET /user-service/dev
```

## Security

The Config Server is protected with basic authentication. All client services must provide credentials to fetch configurations.

```yaml
spring:
  cloud:
    config:
      username: config-admin
      password: config-secret
```

## Client Configuration

To use this config server in other microservices, add the following to `bootstrap.yml`:

```yaml
spring:
  cloud:
    config:
      uri: http://localhost:8888
      username: config-admin
      password: config-secret
      fail-fast: true
```

## Testing

```bash
# Run unit tests
mvn test

# Run integration tests
mvn verify
```

## Monitoring

- **Health**: http://localhost:8888/actuator/health
- **Info**: http://localhost:8888/actuator/info
- **Metrics**: http://localhost:8888/actuator/metrics

## Production Considerations

1. **Security**: Change default credentials
2. **Git Repository**: Use remote Git repository (GitHub, GitLab, etc.)
3. **High Availability**: Deploy multiple instances behind a load balancer
4. **Encryption**: Enable configuration encryption for sensitive properties
5. **Monitoring**: Integrate with Prometheus/Grafana for monitoring

## Troubleshooting

### Config not loading
- Verify Git repository is accessible
- Check application name matches configuration file name
- Ensure profile is correctly set

### Authentication failures
- Verify credentials in client configuration
- Check Spring Security configuration

## License

Copyright © 2024 SkillCart
