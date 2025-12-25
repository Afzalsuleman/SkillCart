# SkillCart Backend Microservices Platform

A scalable, trust-driven backend platform to connect blue-collar workers with customers using a Swiggy/Zomato-style service marketplace model.

## 🚀 Project Status

**Current Phase**: Phase 1 - Infrastructure Foundation ✅ COMPLETED
**Overall Progress**: 29% (4/14 services completed)
**Last Updated**: 2024-12-26

## 📋 Overview

SkillCart is a microservices-based backend platform that enables:
- **Customers** to book skilled workers (electricians, plumbers, technicians)
- **Workers** to receive job requests and provide services
- **Platform** to manage job lifecycle, payments, and quality enforcement

### Key Features
- Diagnosis-based job pricing
- Controlled pricing model
- Real-time worker tracking
- Multi-stage job workflow (15 states)
- Secure payment processing
- Rating and review system
- Dispute resolution mechanism

## 🏗️ Architecture

### Microservices (14 total)

#### Infrastructure Services (Phase 1) ✅
1. **config-service** - Centralized configuration management
2. **discovery-service** - Service discovery (Eureka)
3. **api-gateway** - API Gateway with auth, rate limiting, routing
4. **common-lib** - Shared DTOs, enums, exceptions, utilities

#### Core Services (Phases 2-5)
5. **auth-service** - OTP-based authentication, JWT tokens
6. **user-service** - Customer profile and address management
7. **worker-service** - Worker onboarding, KYC, availability, wallet
8. **service-catalog** - Service definitions and metadata
9. **pricing-service** - Dynamic pricing with surge logic
10. **job-service** - Job orchestration and state machine
11. **payment-service** - Payment processing (Razorpay integration)

#### Supporting Services (Phases 6-7)
12. **notification-service** - SMS/Push notifications via Kafka
13. **rating-service** - Ratings and reviews
14. **dispute-service** - Dispute management
15. **admin-service** - Admin operations and dashboards

## 🛠️ Technology Stack

| Category | Technologies |
|----------|-------------|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.2+, Spring Cloud 2023.0.0 |
| **API Gateway** | Spring Cloud Gateway |
| **Service Discovery** | Netflix Eureka |
| **Configuration** | Spring Cloud Config Server |
| **Database** | PostgreSQL 14+ (per service) |
| **Cache** | Redis 6+ |
| **Message Broker** | Apache Kafka 3.x |
| **Resilience** | Resilience4j (Circuit Breaker, Rate Limiter) |
| **Tracing** | Micrometer + Zipkin/Jaeger |
| **Containerization** | Docker + Docker Compose |
| **Testing** | JUnit 5, Mockito, Testcontainers |
| **Build Tool** | Maven 3.9+ |

## 📁 Project Structure

```
SkillCart/
├── pom.xml                          # Parent POM
├── docker-compose.yml               # Docker orchestration
├── development.md                   # Detailed progress tracker
├── common-lib/                      # Shared library
│   ├── src/
│   │   ├── main/java/com/skillcart/common/
│   │   │   ├── dto/                 # ErrorResponse, ApiResponse, PaginatedResponse
│   │   │   ├── enums/               # JobStatus, PaymentStatus
│   │   │   ├── exceptions/          # GlobalExceptionHandler
│   │   │   └── utils/               # JwtUtils, CorrelationIdFilter
│   │   └── test/
│   └── pom.xml
├── config-service/                  # Config Server
│   ├── src/
│   ├── Dockerfile
│   ├── README.md
│   └── pom.xml
├── config-repo/                     # Git-backed configuration
│   ├── application.yml
│   ├── application-dev.yml
│   └── application-prod.yml
├── discovery-service/               # Eureka Server
│   ├── src/
│   ├── Dockerfile
│   ├── README.md
│   └── pom.xml
├── api-gateway/                     # API Gateway
│   ├── src/
│   ├── Dockerfile
│   ├── README.md
│   └── pom.xml
└── [future microservices...]
```

## 🚀 Quick Start

### Prerequisites

- Java 17
- Maven 3.9+
- Docker & Docker Compose (recommended)
- Git

### Using Docker Compose (Recommended)

```bash
# Clone the repository
cd SkillCart

# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down
```

**Services will be available at:**
- **API Gateway**: http://localhost:8080
- **Eureka Dashboard**: http://localhost:8761
- **Config Server**: http://localhost:8888
- **Zipkin UI**: http://localhost:9411
- **PostgreSQL**: localhost:5432
- **Redis**: localhost:6379
- **Kafka**: localhost:9092

### Manual Setup

```bash
# Build all modules
mvn clean install

# Start services in order:

# 1. Config Service
cd config-service
mvn spring-boot:run

# 2. Discovery Service
cd discovery-service
mvn spring-boot:run

# 3. API Gateway
cd api-gateway
mvn spring-boot:run
```

## 📊 Phase-wise Development Plan

### ✅ Phase 1: Infrastructure Foundation (Weeks 1-2) - COMPLETED
- Config Service with Git-backed configuration
- Eureka Server for service discovery
- API Gateway with JWT auth, rate limiting, circuit breakers
- Common library with shared components
- Docker Compose orchestration
- **Status**: 100% Complete

### 🔄 Phase 2: Authentication & User Management (Weeks 3-4)
- auth-service: OTP login, JWT token management
- user-service: Customer profiles, address management
- **Status**: Not Started

### 🔄 Phase 3: Worker & Service Catalog (Weeks 5-7)
- worker-service: Worker onboarding, KYC, availability
- service-catalog: Service definitions
- pricing-service: Dynamic pricing engine
- **Status**: Not Started

### 🔄 Phase 4: Job Management (Weeks 8-10)
- job-service: Job orchestration, state machine, worker assignment
- **Status**: Not Started

### 🔄 Phase 5: Payment & Wallet (Weeks 11-12)
- payment-service: Razorpay integration, wallet management
- **Status**: Not Started

### 🔄 Phase 6: Notifications & Quality (Weeks 13-14)
- notification-service: SMS/Push notifications
- rating-service: Ratings and reviews
- dispute-service: Dispute resolution
- **Status**: Not Started

### 🔄 Phase 7: Admin & Polish (Week 15)
- admin-service: Admin dashboard and operations
- **Status**: Not Started

### 🔄 Phase 8: Production Readiness (Week 16)
- Performance testing, security hardening, documentation
- **Status**: Not Started

**📖 Detailed Progress**: See [development.md](./development.md)

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run tests with coverage
mvn test jacoco:report

# Run integration tests
mvn verify

# Run specific service tests
cd config-service
mvn test
```

## 📡 API Documentation

### Gateway Routes

All requests go through the API Gateway at `http://localhost:8080/api`

| Endpoint | Service | Auth Required |
|----------|---------|---------------|
| `/api/auth/**` | auth-service | No |
| `/api/users/**` | user-service | Yes |
| `/api/workers/**` | worker-service | Yes |
| `/api/services/**` | service-catalog | Yes |
| `/api/pricing/**` | pricing-service | Yes |
| `/api/jobs/**` | job-service | Yes |
| `/api/payments/**` | payment-service | Yes |
| `/api/notifications/**` | notification-service | Yes |
| `/api/ratings/**` | rating-service | Yes |
| `/api/disputes/**` | dispute-service | Yes |
| `/api/admin/**` | admin-service | Yes (Admin only) |

### Authentication

Protected endpoints require JWT token:

```bash
# Login (future)
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"phone": "+919876543210", "otp": "123456"}'

# Use token in subsequent requests
curl -H "Authorization: Bearer <jwt-token>" \
     http://localhost:8080/api/users/me
```

## 🔒 Security

- JWT-based stateless authentication
- Role-based access control (CUSTOMER, WORKER, ADMIN)
- Rate limiting per user (100 req/min)
- Circuit breakers for resilience
- Correlation IDs for request tracing
- Encrypted configuration for sensitive properties

## 📈 Monitoring & Observability

### Health Checks
```bash
# API Gateway
curl http://localhost:8080/actuator/health

# Discovery Service
curl http://localhost:8761/actuator/health

# Config Service
curl http://localhost:8888/actuator/health
```

### Distributed Tracing
Access Zipkin UI: http://localhost:9411

### Service Registry
Access Eureka Dashboard: http://localhost:8761

## 🤝 Contributing

1. Follow the phase-wise development plan
2. Write tests first (TDD approach)
3. Maintain 85%+ code coverage
4. Update development.md with progress
5. Document all APIs
6. Follow Spring Boot best practices

## 📝 Development Guidelines

### Code Standards
- Java 17 features preferred
- Lombok for boilerplate reduction
- JavaDoc for public APIs
- Follow package structure: controller → service → repository

### Testing Standards
- Unit tests with JUnit 5 + Mockito
- Integration tests with Testcontainers
- Target: 85%+ unit test coverage, 70%+ integration coverage

### Database Standards
- One database per service (no shared databases)
- Flyway/Liquibase for migrations
- Proper indexing on frequently queried columns

### API Standards
- RESTful conventions
- Consistent error responses via GlobalExceptionHandler
- Pagination for list endpoints
- Correlation IDs for all requests

## 📚 Documentation

- **Project Roadmap**: [development.md](./development.md)
- **Requirements**: [docs/SkillKart_Backend_Requirements.md](./docs/SkillKart_Backend_Requirements.md)
- **Technical Design**: [tech-design.md](./tech-design.md)
- **Design Review**: [tech-design-review.md](./tech-design-review.md)

### Service Documentation
- [Config Service README](./config-service/README.md)
- [Discovery Service README](./discovery-service/README.md)
- [API Gateway README](./api-gateway/README.md)

## 🐛 Troubleshooting

### Services not registering with Eureka
- Check if discovery-service is running
- Verify `eureka.client.serviceUrl.defaultZone` in configuration
- Check Docker network connectivity

### Config Server not serving configurations
- Verify config-repo is accessible
- Check Git repository path in application.yml
- Ensure config-repo has committed changes

### API Gateway returns 503
- Verify target service is registered in Eureka
- Check circuit breaker status
- Review service health endpoints

## 📞 Support

For questions or issues:
- Check the [development.md](./development.md) for detailed progress
- Review service-specific README files
- Check technical design documents

## 📄 License

Copyright © 2024 SkillCart. All rights reserved.

---

**Built with ❤️ using Spring Boot & Spring Cloud**
