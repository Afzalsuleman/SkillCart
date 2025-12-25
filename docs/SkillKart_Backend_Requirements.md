# SkillKart – Backend Requirements (Microservices Architecture)

## Version
v1.1 (Refined for MVP & AI-Assisted Development)

## Scope
Backend only
Frontend (Mobile/Web) will be developed separately.

---

## 1. Objective

Build a scalable, trust-driven backend platform to connect blue-collar workers (electricians, plumbers, technicians) with customers using a Swiggy/Zomato-style service marketplace model, with controlled pricing, diagnosis-based jobs, and strong quality enforcement.

---

## 2. Architectural Principles

- **Microservices First:** Database per service (no shared DBs).
- **Event-Driven:** Kafka for async flows and state consistency.
- **Fail Fast & Recover:** Circuit breakers for synchronous dependencies.
- **Observability:** Distributed tracing from Day 1.
- **Strict Boundaries:** No business logic in shared libraries.
- **Auditability:** All job state changes must be logged.

---

## 3. Technology Stack

- **Language:** Java 17
- **Framework:** Spring Boot 3.x
- **API Gateway:** Spring Cloud Gateway
- **Service Discovery:** Eureka / Kubernetes DNS
- **Config Management:** Spring Cloud Config
- **Auth:** JWT (Stateless)
- **Database:** PostgreSQL (per service)
- **Cache:** Redis (for session data & pricing buckets)
- **Messaging:** Kafka (Event Streaming)
- **Resilience:** Resilience4j (Circuit Breakers, Rate Limiters)
- **Observability:** Micrometer Tracing + Zipkin/Jaeger
- **Payments:** Razorpay
- **Containerization:** Docker & Docker Compose

---

## 4. High-Level Architecture

Client
→ API Gateway (Routing, Rate Limiting, Auth Check)
→ Individual Microservices (Business Logic)
→ Kafka (Async Events / Sagas)
→ Supporting Services

---

## 5. Microservices List

### Core Services
1. **auth-service**
2. **user-service**
3. **worker-service**
4. **service-catalog**
5. **pricing-service**
6. **job-service** (Orchestrator)
7. **payment-service**

### Supporting Services
8. **notification-service**
9. **rating-service**
10. **dispute-service**
11. **admin-service**

---

## 6. Service Responsibilities & Schemas

### 6.1 auth-service
**Responsibilities:** OTP login, JWT Token issuance (Access + Refresh tokens).
**Database:**
```sql
auth_user(
  user_id UUID PK,
  phone VARCHAR UNIQUE,
  role VARCHAR, -- CUSTOMER, WORKER, ADMIN
  is_active BOOLEAN
)
```
### 6.2 user-service
**Responsibilities:** Customer profile, Address management (CRUD). 
**Database:**

```sql
users(
  id UUID PK,
  name VARCHAR,
  email VARCHAR,
  phone VARCHAR,
  profile_pic_url VARCHAR
)
addresses(
  id UUID PK,
  user_id UUID FK,
  latitude DOUBLE,
  longitude DOUBLE,
  formatted_address TEXT
)
```
## 6.3 worker-service
**Responsibilities:** Worker onboarding, KYC status, Real-time availability (Redis), Wallet. Database:

```sql
workers(
  id UUID PK,
  skill_id UUID,
  city VARCHAR,
  is_verified BOOLEAN,
  kyc_status VARCHAR, -- PENDING, APPROVED, REJECTED
  overall_rating FLOAT,
  wallet_balance DECIMAL
)
```
## 6.4 service-catalog
**Responsibilities:** Service definitions, Metadata. Database:

```sql
categories(
  id UUID PK,
  name VARCHAR, -- e.g., "Plumbing"
  icon_url VARCHAR
)
services(
  id UUID PK,
  category_id UUID FK,
  name VARCHAR, -- e.g., "Tap Repair"
  base_price DECIMAL
)
```
## 6.5 pricing-service (CRITICAL)
**Responsibilities:** Dynamic pricing logic, surge pricing, diagnosis fee calculation. 
**Database:**
```sql
pricing_rules(
  id UUID PK,
  service_id UUID,
  city_tier VARCHAR, -- TIER_1, TIER_2
  base_fee DECIMAL,
  hourly_rate DECIMAL
)
```
## Note: Use Redis to cache pricing rules to reduce latency.

## 6.6 job-service (CORE ORCHESTRATOR)
**Responsibilities:** Job State Machine, Worker Assignment logic, Saga Orchestration. 
**Database:**

```sql
jobs(
  id UUID PK,
  customer_id UUID,
  worker_id UUID,
  service_id UUID,
  status VARCHAR, -- See Section 7
  diagnosis_fee DECIMAL,
  final_quoted_price DECIMAL,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
)
job_events(
  id UUID PK,
  job_id UUID,
  event_type VARCHAR, -- JOB_STARTED, LOCATION_REACHED
  payload JSONB,
  timestamp TIMESTAMP
)
```
## 6.7 payment-service
**Responsibilities:** Integration with Razorpay, Webhook handling, Ledger updates. 
**Database:**

```sql
transactions(
  id UUID PK,
  job_id UUID,
  razorpay_order_id VARCHAR,
  amount DECIMAL,
  status VARCHAR, -- PENDING, SUCCESS, FAILED, REFUNDED
  type VARCHAR -- CREDIT, DEBIT
)
```
## 7. Job Lifecycle (State Machine)
**The job-service strictly enforces these transitions:**
```text
customer-app / web
│
▼
job-service (Create Job)
│
▼
Database (PostgreSQL)
┌──────────────────┐
│ jobs (CREATED)   │
└──────────────────┘
│
▼
job-service (Worker Assignment)
│
▼
worker-service (Availability Check)
│
▼
Database (PostgreSQL)
┌──────────────────┐
│ jobs (ASSIGNED)  │
└──────────────────┘
│
▼
worker-app (Accepts Job)
│
▼
job-service
│
▼
Database (PostgreSQL)
┌────────────────────────┐
│ jobs (WORKER_ARRIVED)  │
└────────────────────────┘
│
▼
worker-app (Diagnosis Submitted)
│
▼
job-service
│
▼
Database (PostgreSQL)
┌──────────────────────────────┐
│ jobs (DIAGNOSIS_COMPLETED)   │
└──────────────────────────────┘
│
▼
customer-app (Quote Approval)
│
▼
job-service
│
▼
Database (PostgreSQL)
┌────────────────────────┐
│ jobs (QUOTE_APPROVED)  │
└────────────────────────┘
│
▼
worker-app (Work Starts)
│
▼
job-service
│
▼
Database (PostgreSQL)
┌──────────────────────┐
│ jobs (IN_PROGRESS)  │
└──────────────────────┘
│
▼
worker-app (Marks Complete)
│
▼
job-service
│
▼
Kafka Broker
┌──────────────────────────┐
│ job_payment_initiated    │
└──────────────────────────┘
│
▼
payment-service (Kafka Consumer)
│
▼
Razorpay Gateway
│
▼
payment-service
│
▼
Kafka Broker
┌────────────────────────┐
│ payment_success_event  │
└────────────────────────┘
│
▼
job-service (Kafka Consumer)
│
▼
Database (PostgreSQL)
┌──────────────────┐
│ jobs (PAID)      │
└──────────────────┘
│
▼
worker-service (Wallet Update)
```

## 8. Inter-Service Communication & Reliability
### 8.1 Synchronous (REST / Feign Client)
Use Resilience4j Circuit Breakers here. If a service is down, fallback gracefully.

**job-service → worker-service:** To check worker availability before assignment.

**job-service → pricing-service:** To calculate estimates.

**Fallback:** If pricing-service is down, use last known standard rates from local cache.

### 8.2 Asynchronous (Kafka)
**Used for Sagas and non-critical updates.**

**Topic:** job-events

**Topic:** payment-events

**Topic:** notification-events

### 8.3 Distributed Transaction (Saga Pattern)
**Scenario:** Job Completion & Payment

**Job Service:** User clicks "Pay". Publishes INITIATE_PAYMENT.

**Payment Service:** Consumes event. Interacts with Razorpay.

**Payment Service:** Publishes PAYMENT_SUCCESS (or PAYMENT_FAILED).

### Job Service:

**On SUCCESS:** Updates Job Status to PAID.

**On FAILED:** Notify user to retry.

**Worker Service:** Consumes PAYMENT_SUCCESS → Updates Worker Wallet Balance.

## 9. Key API Contracts (JSON Examples)
- Providing these schemas helps AI generators avoid guessing field names.

#### POST /jobs/create

```json

{
  "customerId": "uuid-string",
  "serviceId": "uuid-string",
  "addressId": "uuid-string",
  "scheduleTime": "2023-10-27T10:00:00Z",
  "description": "Leaking tap in kitchen under the sink"
}
```
#### POST /worker/update-status

```json

{
  "workerId": "uuid-string",
  "status": "AVAILABLE", 
  "currentLocation": {
    "lat": 12.9716,
    "lng": 77.5946
  }
}
```
## 10. Shared Library (common-lib) Rules
To prevent tight coupling, the common-lib module must ONLY contain:

- **Global DTOs** (e.g., ErrorResponse, PaginatedResponse)

- **Global Enums** (e.g., JobStatus, PaymentStatus)

- **Utils** (e.g., DateUtils, JwtUtils)

- **Exceptions** (e.g., GlobalExceptionHandler)

- **FORBIDDEN:** No Entity classes, no Repository interfaces, no Business Logic.

## 11. Development Roadmap
- ### Phase 1: The Backbone

- **Setup Config Server & Discovery Server (Eureka).**

- **Build Gateway & Auth Service.**

- **Implement Centralized Logging (Zipkin config).**

## Phase 2: Core Business Logic

- **User & Worker Services (CRUD).**

- **Job Service (State Machine only, mocked payment).**

- **Pricing Service.**

## Phase 3: The Money & Polish

- **Payment Service (Razorpay integration).**

- **Notification Service (Kafka Consumers).**

- **Saga Implementation (Ensuring consistency).**

## 12. Non-Functional Requirements
- **API Latency: p95 < 300ms.**

- **Tracing: All HTTP requests must carry X-Correlation-ID.**

- **Database: Liquibase/Flyway for schema migrations.**

- **Testing: JUnit 5 + Mockito for Unit tests; Testcontainers for Integration tests.**