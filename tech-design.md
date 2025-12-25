# Technical Design: SkillCart Backend Microservices Platform

## 1. Overview
- **Estimated Complexity**: High
- **Project Type**: Greenfield microservices-based marketplace platform
- **Target Timeline**: 3-4 months for MVP
- **Team Size**: 6-8 backend developers
- **Scale**: Expected to handle 10K+ daily active users initially, scaling to 100K+

## 2. Business Requirements Summary

SkillCart is a trust-driven service marketplace connecting blue-collar workers (electricians, plumbers, technicians) with customers, following a Swiggy/Zomato-style model. The platform enforces controlled pricing with diagnosis-based job workflows, maintains service quality through ratings and dispute resolution, and ensures secure payment processing with integrated wallet management for workers.

Key business objectives:
- Enable rapid, reliable matching between customers and verified workers
- Implement transparent, diagnosis-based pricing to build customer trust
- Maintain service quality through ratings, reviews, and dispute management
- Ensure secure payment processing with Razorpay integration
- Provide real-time job tracking and status updates
- Support worker financial management through integrated wallets

## 3. Technical Requirements

### 3.1 Functional Requirements

1. **Authentication & Authorization**
   - OTP-based authentication for customers and workers
   - JWT token management with refresh token support
   - Role-based access control (CUSTOMER, WORKER, ADMIN)
   - Stateless authentication for horizontal scalability

2. **User Management**
   - Customer profile management with multiple addresses
   - Worker onboarding with KYC verification
   - Real-time worker availability tracking
   - Worker skill and certification management

3. **Service Catalog & Pricing**
   - Hierarchical service categorization
   - Dynamic pricing based on city tiers
   - Surge pricing during peak demand
   - Diagnosis fee calculation
   - Service-specific metadata and requirements

4. **Job Management**
   - Complex state machine for job lifecycle
   - Intelligent worker assignment algorithm
   - Diagnosis and quote approval workflow
   - Real-time job tracking
   - Job history and audit trail

5. **Payment Processing**
   - Razorpay integration for payment collection
   - Worker wallet management
   - Commission calculation and deduction
   - Refund processing for disputes
   - Transaction ledger maintenance

6. **Quality Assurance**
   - Bi-directional rating system
   - Review and feedback management
   - Dispute filing and resolution
   - Worker performance metrics

7. **Communication**
   - Real-time notifications (SMS, Push, Email)
   - In-app messaging for job-related communication
   - Automated status updates

### 3.2 Non-Functional Requirements

1. **Performance**
   - API response time: p95 < 300ms
   - Database query execution: < 100ms
   - Real-time updates: < 2 seconds latency
   - Concurrent users: Support 10K+ concurrent connections

2. **Scalability**
   - Horizontal scaling for all services
   - Database sharding capability
   - Auto-scaling based on load
   - Graceful handling of traffic spikes

3. **Reliability**
   - 99.9% uptime SLA for critical services
   - Circuit breakers for fault isolation
   - Retry mechanisms with exponential backoff
   - Graceful degradation for non-critical features

4. **Security**
   - End-to-end encryption for sensitive data
   - PCI DSS compliance for payment processing
   - OWASP Top 10 protection
   - Regular security audits
   - Data privacy compliance (GDPR ready)

5. **Observability**
   - Distributed tracing across all services
   - Centralized logging with correlation IDs
   - Real-time metrics and monitoring
   - Alert mechanisms for critical issues
   - Business metrics dashboards

## 4. Architecture Overview

### 4.1 High-Level Design

The system follows a microservices architecture with event-driven communication patterns:

```
┌─────────────────────────────────────────────────────────────┐
│                    Client Applications                      │
│         (Customer Mobile, Worker Mobile, Admin Web)         │
└─────────────────────────────────────────────────────────────┘
                               │
                               ▼
┌─────────────────────────────────────────────────────────────┐
│                      API Gateway                            │
│    (Spring Cloud Gateway - Routing, Rate Limiting, Auth)    │
└─────────────────────────────────────────────────────────────┘
                               │
        ┌──────────────────────┼──────────────────────┐
        ▼                      ▼                      ▼
┌─────────────┐        ┌─────────────┐        ┌─────────────┐
│Core Services│        │Support Svcs │        │Infra Services│
│             │        │             │        │             │
│- Auth       │        │- Notification│       │- Config     │
│- User       │        │- Rating     │        │- Discovery  │
│- Worker     │        │- Dispute    │        │- Monitoring │
│- Job        │        │- Admin      │        └─────────────┘
│- Payment    │        └─────────────┘
│- Pricing    │                │
│- Catalog    │                │
└─────────────┘                │
        │                      │
        └──────────┬───────────┘
                   │
          ┌────────▼────────┐
          │   Message Bus   │
          │    (Kafka)      │
          └────────┬────────┘
                   │
     ┌─────────────┼─────────────┐
     ▼             ▼             ▼
┌─────────┐  ┌─────────┐  ┌─────────┐
│PostgreSQL│  │  Redis  │  │   S3    │
│Databases │  │  Cache  │  │ Storage │
└─────────┘  └─────────┘  └─────────┘
```

### 4.2 Affected Microservices

**Core Services:**
1. **auth-service**: Authentication, authorization, JWT management
2. **user-service**: Customer profiles, address management
3. **worker-service**: Worker profiles, KYC, availability, wallet
4. **service-catalog**: Service definitions, categories, metadata
5. **pricing-service**: Dynamic pricing, surge calculation
6. **job-service**: Job orchestration, state machine, assignment
7. **payment-service**: Payment processing, Razorpay integration

**Supporting Services:**
8. **notification-service**: Multi-channel notifications
9. **rating-service**: Reviews and ratings management
10. **dispute-service**: Dispute resolution workflow
11. **admin-service**: Admin operations, dashboards

**Infrastructure Services:**
12. **config-service**: Centralized configuration
13. **discovery-service**: Service discovery (Eureka)
14. **api-gateway**: Request routing, rate limiting

## 5. Detailed Design

### 5.1 Data Model

#### 5.1.1 Auth Service (PostgreSQL)

```sql
-- User Authentication
CREATE TABLE auth_users (
    user_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    phone VARCHAR(15) UNIQUE NOT NULL,
    country_code VARCHAR(5) DEFAULT '+91',
    role VARCHAR(20) NOT NULL,
    is_active BOOLEAN DEFAULT true,
    is_verified BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- OTP Management
CREATE TABLE otp_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    phone VARCHAR(15) NOT NULL,
    otp_hash VARCHAR(255) NOT NULL,
    purpose VARCHAR(50) NOT NULL, -- LOGIN, VERIFICATION, RESET
    attempts INTEGER DEFAULT 0,
    expires_at TIMESTAMP NOT NULL,
    verified_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Refresh Tokens
CREATE TABLE refresh_tokens (
    token_id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES auth_users(user_id),
    token_hash VARCHAR(255) UNIQUE NOT NULL,
    device_id VARCHAR(100),
    expires_at TIMESTAMP NOT NULL,
    revoked BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_auth_phone ON auth_users(phone);
CREATE INDEX idx_otp_phone_purpose ON otp_records(phone, purpose);
CREATE INDEX idx_refresh_user ON refresh_tokens(user_id);
```

#### 5.1.2 User Service (PostgreSQL)

```sql
-- User Profiles
CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(15) UNIQUE NOT NULL,
    profile_pic_url VARCHAR(500),
    preferred_language VARCHAR(10) DEFAULT 'en',
    notification_preferences JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- User Addresses
CREATE TABLE addresses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID REFERENCES users(id),
    address_type VARCHAR(20) DEFAULT 'HOME',
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    landmark VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pincode VARCHAR(10) NOT NULL,
    latitude DECIMAL(10,8) NOT NULL,
    longitude DECIMAL(11,8) NOT NULL,
    formatted_address TEXT,
    is_default BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_user_phone ON users(phone);
CREATE INDEX idx_address_user ON addresses(user_id);
CREATE INDEX idx_address_location ON addresses(latitude, longitude);
```

#### 5.1.3 Worker Service (PostgreSQL)

```sql
-- Worker Profiles
CREATE TABLE workers (
    id UUID PRIMARY KEY,
    user_id UUID UNIQUE NOT NULL,
    worker_code VARCHAR(20) UNIQUE NOT NULL,
    city VARCHAR(100) NOT NULL,
    service_areas JSONB, -- Array of area codes/polygons
    is_verified BOOLEAN DEFAULT false,
    verification_date TIMESTAMP,
    kyc_status VARCHAR(20) DEFAULT 'PENDING',
    background_check_status VARCHAR(20) DEFAULT 'PENDING',
    overall_rating DECIMAL(3,2) DEFAULT 0.00,
    total_jobs INTEGER DEFAULT 0,
    success_rate DECIMAL(5,2) DEFAULT 0.00,
    wallet_balance DECIMAL(10,2) DEFAULT 0.00,
    is_available BOOLEAN DEFAULT false,
    last_active_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Worker Skills
CREATE TABLE worker_skills (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    worker_id UUID REFERENCES workers(id),
    skill_id UUID NOT NULL,
    proficiency_level VARCHAR(20), -- BEGINNER, INTERMEDIATE, EXPERT
    years_experience INTEGER,
    certifications JSONB,
    is_primary BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- KYC Documents
CREATE TABLE kyc_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    worker_id UUID REFERENCES workers(id),
    document_type VARCHAR(50) NOT NULL,
    document_number VARCHAR(100),
    document_url VARCHAR(500) NOT NULL,
    verification_status VARCHAR(20) DEFAULT 'PENDING',
    verified_by UUID,
    verified_at TIMESTAMP,
    rejection_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Bank Accounts
CREATE TABLE bank_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    worker_id UUID REFERENCES workers(id),
    account_holder_name VARCHAR(100) NOT NULL,
    account_number VARCHAR(50) NOT NULL,
    ifsc_code VARCHAR(15) NOT NULL,
    bank_name VARCHAR(100),
    is_primary BOOLEAN DEFAULT true,
    is_verified BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Wallet Transactions
CREATE TABLE wallet_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    worker_id UUID REFERENCES workers(id),
    transaction_type VARCHAR(20) NOT NULL, -- CREDIT, DEBIT, WITHDRAWAL
    amount DECIMAL(10,2) NOT NULL,
    balance_after DECIMAL(10,2) NOT NULL,
    reference_type VARCHAR(50),
    reference_id UUID,
    description TEXT,
    status VARCHAR(20) DEFAULT 'COMPLETED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_worker_city ON workers(city);
CREATE INDEX idx_worker_available ON workers(is_available, city);
CREATE INDEX idx_wallet_worker ON wallet_transactions(worker_id);
```

#### 5.1.4 Service Catalog (PostgreSQL)

```sql
-- Service Categories
CREATE TABLE categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) UNIQUE NOT NULL,
    slug VARCHAR(100) UNIQUE NOT NULL,
    description TEXT,
    icon_url VARCHAR(500),
    banner_url VARCHAR(500),
    display_order INTEGER DEFAULT 0,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Services
CREATE TABLE services (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    category_id UUID REFERENCES categories(id),
    name VARCHAR(200) NOT NULL,
    slug VARCHAR(200) UNIQUE NOT NULL,
    description TEXT,
    short_description VARCHAR(500),
    base_price DECIMAL(10,2) NOT NULL,
    min_price DECIMAL(10,2),
    max_price DECIMAL(10,2),
    price_type VARCHAR(20), -- FIXED, HOURLY, QUOTE_BASED
    estimated_duration_minutes INTEGER,
    requires_diagnosis BOOLEAN DEFAULT true,
    warranty_days INTEGER DEFAULT 0,
    tags JSONB,
    metadata JSONB,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Service Requirements
CREATE TABLE service_requirements (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    service_id UUID REFERENCES services(id),
    requirement_type VARCHAR(50), -- SKILL, TOOL, CERTIFICATION
    requirement_value JSONB,
    is_mandatory BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_service_category ON services(category_id);
CREATE INDEX idx_service_active ON services(is_active);
```

#### 5.1.5 Pricing Service (PostgreSQL)

```sql
-- Pricing Rules
CREATE TABLE pricing_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    service_id UUID NOT NULL,
    city_tier VARCHAR(20) NOT NULL,
    base_fee DECIMAL(10,2) NOT NULL,
    diagnosis_fee DECIMAL(10,2) DEFAULT 0,
    hourly_rate DECIMAL(10,2),
    minimum_charge DECIMAL(10,2),
    weekend_multiplier DECIMAL(3,2) DEFAULT 1.0,
    night_multiplier DECIMAL(3,2) DEFAULT 1.0,
    effective_from DATE NOT NULL,
    effective_to DATE,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Surge Pricing
CREATE TABLE surge_pricing (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    city VARCHAR(100) NOT NULL,
    area_code VARCHAR(50),
    service_category_id UUID,
    surge_multiplier DECIMAL(3,2) NOT NULL,
    reason VARCHAR(255),
    starts_at TIMESTAMP NOT NULL,
    ends_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- City Tiers
CREATE TABLE city_tiers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    city_name VARCHAR(100) UNIQUE NOT NULL,
    tier VARCHAR(20) NOT NULL,
    state VARCHAR(100),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_pricing_service_city ON pricing_rules(service_id, city_tier);
CREATE INDEX idx_surge_active ON surge_pricing(city, starts_at, ends_at);
```

#### 5.1.6 Job Service (PostgreSQL)

```sql
-- Jobs
CREATE TABLE jobs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_number VARCHAR(20) UNIQUE NOT NULL,
    customer_id UUID NOT NULL,
    worker_id UUID,
    service_id UUID NOT NULL,
    address_id UUID NOT NULL,
    status VARCHAR(30) NOT NULL,
    priority VARCHAR(20) DEFAULT 'NORMAL',
    scheduled_date DATE,
    scheduled_time_slot VARCHAR(20),
    actual_start_time TIMESTAMP,
    actual_end_time TIMESTAMP,
    diagnosis_fee DECIMAL(10,2),
    diagnosis_notes TEXT,
    quoted_price DECIMAL(10,2),
    final_price DECIMAL(10,2),
    customer_notes TEXT,
    worker_notes TEXT,
    cancellation_reason TEXT,
    cancelled_by VARCHAR(20),
    cancelled_at TIMESTAMP,
    rating_id UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Job Events (Event Sourcing)
CREATE TABLE job_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id UUID REFERENCES jobs(id),
    event_type VARCHAR(50) NOT NULL,
    event_data JSONB NOT NULL,
    actor_type VARCHAR(20) NOT NULL,
    actor_id UUID NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Job Assignments
CREATE TABLE job_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id UUID REFERENCES jobs(id),
    worker_id UUID NOT NULL,
    assignment_type VARCHAR(20), -- AUTO, MANUAL, REASSIGNMENT
    distance_km DECIMAL(5,2),
    estimated_arrival_time INTEGER,
    offered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMP,
    response VARCHAR(20), -- ACCEPTED, REJECTED, EXPIRED
    rejection_reason VARCHAR(100)
);

-- Job Images
CREATE TABLE job_images (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    job_id UUID REFERENCES jobs(id),
    image_url VARCHAR(500) NOT NULL,
    image_type VARCHAR(20), -- BEFORE, AFTER, DIAGNOSIS
    uploaded_by UUID NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_job_customer ON jobs(customer_id);
CREATE INDEX idx_job_worker ON jobs(worker_id);
CREATE INDEX idx_job_status ON jobs(status);
CREATE INDEX idx_job_scheduled ON jobs(scheduled_date);
CREATE INDEX idx_job_events_job ON job_events(job_id);
```

#### 5.1.7 Payment Service (PostgreSQL)

```sql
-- Payment Transactions
CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_number VARCHAR(30) UNIQUE NOT NULL,
    job_id UUID UNIQUE NOT NULL,
    customer_id UUID NOT NULL,
    worker_id UUID,
    amount DECIMAL(10,2) NOT NULL,
    platform_fee DECIMAL(10,2),
    worker_earnings DECIMAL(10,2),
    status VARCHAR(20) NOT NULL,
    payment_method VARCHAR(30),
    razorpay_order_id VARCHAR(100),
    razorpay_payment_id VARCHAR(100),
    razorpay_signature VARCHAR(500),
    failure_reason TEXT,
    retry_count INTEGER DEFAULT 0,
    processed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Refunds
CREATE TABLE refunds (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    transaction_id UUID REFERENCES transactions(id),
    refund_amount DECIMAL(10,2) NOT NULL,
    refund_reason TEXT,
    razorpay_refund_id VARCHAR(100),
    status VARCHAR(20) NOT NULL,
    processed_at TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Payment Ledger
CREATE TABLE payment_ledger (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reference_type VARCHAR(50) NOT NULL,
    reference_id UUID NOT NULL,
    account_type VARCHAR(20) NOT NULL, -- CUSTOMER, WORKER, PLATFORM
    account_id UUID NOT NULL,
    entry_type VARCHAR(20) NOT NULL, -- DEBIT, CREDIT
    amount DECIMAL(10,2) NOT NULL,
    balance_after DECIMAL(10,2),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_transaction_job ON transactions(job_id);
CREATE INDEX idx_transaction_customer ON transactions(customer_id);
CREATE INDEX idx_ledger_account ON payment_ledger(account_type, account_id);
```

### 5.2 API Design

#### 5.2.1 Authentication APIs

```
POST /api/v1/auth/otp/request
Request: {
    "phone": "+919876543210",
    "purpose": "LOGIN"
}
Response: {
    "requestId": "uuid",
    "expiresIn": 300,
    "message": "OTP sent successfully"
}

POST /api/v1/auth/otp/verify
Request: {
    "requestId": "uuid",
    "otp": "123456"
}
Response: {
    "accessToken": "jwt-token",
    "refreshToken": "refresh-token",
    "expiresIn": 3600,
    "user": {
        "id": "uuid",
        "role": "CUSTOMER",
        "isNewUser": false
    }
}

POST /api/v1/auth/token/refresh
Request: {
    "refreshToken": "refresh-token"
}
Response: {
    "accessToken": "new-jwt-token",
    "refreshToken": "new-refresh-token",
    "expiresIn": 3600
}

POST /api/v1/auth/logout
Headers: Authorization: Bearer <token>
Response: {
    "message": "Logged out successfully"
}
```

#### 5.2.2 User Management APIs

```
GET /api/v1/users/profile
Headers: Authorization: Bearer <token>
Response: {
    "id": "uuid",
    "name": "John Doe",
    "phone": "+919876543210",
    "email": "john@example.com",
    "profilePicUrl": "url",
    "preferredLanguage": "en",
    "addresses": []
}

PUT /api/v1/users/profile
Headers: Authorization: Bearer <token>
Request: {
    "name": "John Doe",
    "email": "john@example.com",
    "preferredLanguage": "en"
}

POST /api/v1/users/addresses
Headers: Authorization: Bearer <token>
Request: {
    "addressType": "HOME",
    "addressLine1": "123 Main St",
    "addressLine2": "Apt 4B",
    "landmark": "Near Park",
    "city": "Bangalore",
    "state": "Karnataka",
    "pincode": "560001",
    "latitude": 12.9716,
    "longitude": 77.5946
}

GET /api/v1/users/addresses
Headers: Authorization: Bearer <token>

PUT /api/v1/users/addresses/{addressId}
Headers: Authorization: Bearer <token>

DELETE /api/v1/users/addresses/{addressId}
Headers: Authorization: Bearer <token>

PUT /api/v1/users/addresses/{addressId}/default
Headers: Authorization: Bearer <token>
```

#### 5.2.3 Worker Management APIs

```
POST /api/v1/workers/onboard
Headers: Authorization: Bearer <token>
Request: {
    "city": "Bangalore",
    "skills": [
        {
            "skillId": "uuid",
            "proficiencyLevel": "EXPERT",
            "yearsExperience": 5
        }
    ],
    "serviceAreas": ["area-code-1", "area-code-2"]
}

POST /api/v1/workers/kyc/submit
Headers: Authorization: Bearer <token>
Content-Type: multipart/form-data
Request: {
    "documentType": "AADHAAR",
    "documentNumber": "xxxx-xxxx-xxxx",
    "documentFile": <file>
}

GET /api/v1/workers/profile
Headers: Authorization: Bearer <token>

PUT /api/v1/workers/availability
Headers: Authorization: Bearer <token>
Request: {
    "isAvailable": true,
    "location": {
        "latitude": 12.9716,
        "longitude": 77.5946
    }
}

GET /api/v1/workers/jobs
Headers: Authorization: Bearer <token>
Query: status=ASSIGNED&page=1&size=20

GET /api/v1/workers/wallet/balance
Headers: Authorization: Bearer <token>

POST /api/v1/workers/wallet/withdraw
Headers: Authorization: Bearer <token>
Request: {
    "amount": 5000,
    "bankAccountId": "uuid"
}

GET /api/v1/workers/wallet/transactions
Headers: Authorization: Bearer <token>
Query: from=2024-01-01&to=2024-01-31&page=1&size=20
```

#### 5.2.4 Service Catalog APIs

```
GET /api/v1/catalog/categories
Response: {
    "categories": [
        {
            "id": "uuid",
            "name": "Plumbing",
            "slug": "plumbing",
            "iconUrl": "url",
            "serviceCount": 15
        }
    ]
}

GET /api/v1/catalog/categories/{categoryId}/services
Query: city=Bangalore
Response: {
    "services": [
        {
            "id": "uuid",
            "name": "Tap Repair",
            "slug": "tap-repair",
            "description": "Fix leaking or broken taps",
            "basePrice": 299,
            "priceType": "FIXED",
            "estimatedDuration": 30,
            "requiresDiagnosis": false
        }
    ]
}

GET /api/v1/catalog/services/{serviceId}
Query: city=Bangalore

GET /api/v1/catalog/search
Query: q=plumbing&city=Bangalore&page=1&size=20
```

#### 5.2.5 Pricing APIs

```
GET /api/v1/pricing/estimate
Query: serviceId=uuid&city=Bangalore&scheduledTime=2024-01-15T10:00:00
Response: {
    "serviceId": "uuid",
    "basePrice": 299,
    "diagnosisFee": 99,
    "surgeMultiplier": 1.2,
    "nightCharges": 0,
    "weekendCharges": 50,
    "estimatedTotal": 478.80,
    "breakdown": {
        "base": 299,
        "diagnosis": 99,
        "surge": 59.80,
        "weekend": 50,
        "tax": 0
    },
    "validUntil": "2024-01-15T10:30:00"
}

GET /api/v1/pricing/surge
Query: city=Bangalore
Response: {
    "isActive": true,
    "multiplier": 1.2,
    "reason": "High demand",
    "validUntil": "2024-01-15T12:00:00"
}
```

#### 5.2.6 Job Management APIs

```
POST /api/v1/jobs
Headers: Authorization: Bearer <token>
Request: {
    "serviceId": "uuid",
    "addressId": "uuid",
    "scheduledDate": "2024-01-15",
    "scheduledTimeSlot": "10:00-12:00",
    "customerNotes": "Gate code: 1234",
    "images": ["url1", "url2"]
}
Response: {
    "jobId": "uuid",
    "jobNumber": "JOB-20240115-0001",
    "status": "CREATED",
    "estimatedPrice": 478.80,
    "scheduledDateTime": "2024-01-15T10:00:00"
}

GET /api/v1/jobs/{jobId}
Headers: Authorization: Bearer <token>

PUT /api/v1/jobs/{jobId}/cancel
Headers: Authorization: Bearer <token>
Request: {
    "reason": "Changed plans"
}

# Worker-specific endpoints
PUT /api/v1/jobs/{jobId}/accept
Headers: Authorization: Bearer <token>

PUT /api/v1/jobs/{jobId}/reject
Headers: Authorization: Bearer <token>
Request: {
    "reason": "Too far"
}

PUT /api/v1/jobs/{jobId}/start
Headers: Authorization: Bearer <token>
Request: {
    "location": {
        "latitude": 12.9716,
        "longitude": 77.5946
    }
}

POST /api/v1/jobs/{jobId}/diagnosis
Headers: Authorization: Bearer <token>
Request: {
    "diagnosisNotes": "Main valve needs replacement",
    "quotedPrice": 1500,
    "estimatedDuration": 60,
    "requiredParts": [
        {
            "name": "Ball valve 1 inch",
            "quantity": 1,
            "price": 500
        }
    ],
    "images": ["url1", "url2"]
}

PUT /api/v1/jobs/{jobId}/complete
Headers: Authorization: Bearer <token>
Request: {
    "finalPrice": 1500,
    "completionNotes": "Replaced main valve",
    "images": ["url1", "url2"]
}

# Customer-specific endpoints
PUT /api/v1/jobs/{jobId}/approve-quote
Headers: Authorization: Bearer <token>

PUT /api/v1/jobs/{jobId}/reject-quote
Headers: Authorization: Bearer <token>
Request: {
    "reason": "Too expensive"
}
```

#### 5.2.7 Payment APIs

```
POST /api/v1/payments/initiate
Headers: Authorization: Bearer <token>
Request: {
    "jobId": "uuid",
    "paymentMethod": "UPI"
}
Response: {
    "orderId": "razorpay_order_id",
    "amount": 1500,
    "currency": "INR",
    "key": "razorpay_key",
    "callbackUrl": "/api/v1/payments/callback"
}

POST /api/v1/payments/verify
Headers: Authorization: Bearer <token>
Request: {
    "razorpayOrderId": "order_id",
    "razorpayPaymentId": "payment_id",
    "razorpaySignature": "signature"
}

POST /api/v1/payments/webhook
Headers: X-Razorpay-Signature: <signature>
Request: <Razorpay webhook payload>

GET /api/v1/payments/history
Headers: Authorization: Bearer <token>
Query: page=1&size=20
```

#### 5.2.8 Rating APIs

```
POST /api/v1/ratings
Headers: Authorization: Bearer <token>
Request: {
    "jobId": "uuid",
    "rating": 5,
    "review": "Excellent service",
    "tags": ["punctual", "professional", "clean_work"]
}

GET /api/v1/ratings/workers/{workerId}
Response: {
    "workerId": "uuid",
    "overallRating": 4.5,
    "totalRatings": 150,
    "distribution": {
        "5": 100,
        "4": 30,
        "3": 15,
        "2": 3,
        "1": 2
    },
    "recentReviews": [],
    "tags": {
        "punctual": 120,
        "professional": 110,
        "clean_work": 95
    }
}
```

### 5.3 Service Layer Design

#### 5.3.1 Job Service - Core State Machine

The job service implements a strict state machine with the following transitions:

```
States:
- CREATED: Initial state when customer creates a job
- FINDING_WORKER: System searching for available workers
- ASSIGNED: Worker assigned to the job
- ACCEPTED: Worker accepted the job
- EN_ROUTE: Worker traveling to customer location
- ARRIVED: Worker reached customer location
- DIAGNOSING: Worker performing diagnosis
- QUOTE_PENDING: Waiting for customer approval on quote
- QUOTE_APPROVED: Customer approved the quote
- IN_PROGRESS: Worker performing the service
- COMPLETED: Work completed
- PAYMENT_PENDING: Awaiting payment
- PAID: Payment successful
- CANCELLED: Job cancelled
- DISPUTED: Under dispute

Valid Transitions:
CREATED → FINDING_WORKER
FINDING_WORKER → ASSIGNED
ASSIGNED → ACCEPTED | FINDING_WORKER (if rejected)
ACCEPTED → EN_ROUTE
EN_ROUTE → ARRIVED
ARRIVED → DIAGNOSING
DIAGNOSING → QUOTE_PENDING
QUOTE_PENDING → QUOTE_APPROVED | CANCELLED
QUOTE_APPROVED → IN_PROGRESS
IN_PROGRESS → COMPLETED
COMPLETED → PAYMENT_PENDING
PAYMENT_PENDING → PAID | DISPUTED
Any state → CANCELLED (with restrictions)
```

#### 5.3.2 Worker Assignment Algorithm

```
1. Fetch available workers in the city
2. Filter by:
   - Required skills for the service
   - Within service area radius (configurable, default 5km)
   - Not already assigned to maximum concurrent jobs
   - KYC verified and active

3. Score workers based on:
   - Distance from job location (30% weight)
   - Overall rating (25% weight)
   - Success rate (20% weight)
   - Response time history (15% weight)
   - Number of similar jobs completed (10% weight)

4. Sort by score and attempt assignment:
   - Send notification to top worker
   - Wait for response (configurable timeout, default 2 minutes)
   - If rejected or timeout, move to next worker
   - Maximum attempts: 5 workers

5. If no worker accepts:
   - Put job in queue for retry
   - Notify customer about delay
   - Escalate to manual assignment after 30 minutes
```

#### 5.3.3 Pricing Calculation Logic

```
Base Price Calculation:
1. Get base price for service from catalog
2. Apply city tier multiplier
3. Check for active surge pricing
4. Apply time-based multipliers:
   - Night charges (8 PM - 6 AM): +20%
   - Weekend charges (Sat-Sun): +15%
5. Add diagnosis fee if applicable
6. Calculate platform fee (15% of total)
7. Round to nearest 10

Dynamic Pricing Factors:
- Demand-supply ratio in area
- Weather conditions
- Special events/holidays
- Historical pricing data
- Competitor pricing (if available)
```

#### 5.3.4 Payment Processing Flow

```
1. Job Completed:
   - Worker marks job as completed
   - System calculates final amount
   - Create pending transaction

2. Payment Initiation:
   - Create Razorpay order
   - Return payment details to client
   - Start payment timeout timer (30 minutes)

3. Payment Verification:
   - Receive payment callback
   - Verify signature
   - Update transaction status

4. Post-Payment:
   - Credit worker wallet (amount - platform fee)
   - Update job status to PAID
   - Send notifications
   - Update analytics

5. Failure Handling:
   - Retry payment up to 3 times
   - Send payment reminder notifications
   - Escalate to support after 24 hours
   - Block customer after repeated failures
```

### 5.4 Integration Points

#### 5.4.1 Internal Service Communication

**Synchronous (REST via Feign Clients):**
- Job Service → Worker Service: Check availability, get worker details
- Job Service → Pricing Service: Calculate estimates
- Job Service → User Service: Get customer details
- Payment Service → Job Service: Update job status
- All Services → Auth Service: Validate tokens

**Asynchronous (Kafka Topics):**
- `job-events`: Job state changes, assignments
- `payment-events`: Payment status updates
- `notification-events`: Trigger notifications
- `rating-events`: New ratings submitted
- `worker-events`: Availability changes, location updates

#### 5.4.2 External Integrations

**Razorpay (Payment Gateway):**
- Create orders
- Verify payments
- Process refunds
- Handle webhooks

**SMS Gateway (Twilio/MSG91):**
- Send OTPs
- Job notifications
- Payment confirmations

**Push Notifications (FCM/APNS):**
- Real-time job updates
- Worker notifications
- Marketing messages

**Maps Service (Google Maps):**
- Geocoding addresses
- Distance calculations
- Route optimization

**Storage Service (AWS S3/Cloudinary):**
- Profile pictures
- Job images
- KYC documents

## 6. Implementation Plan

### 6.1 Dependencies

**Technical Dependencies:**
- Java 17 and Spring Boot 3.x
- PostgreSQL 14+ for each service
- Redis 6+ for caching
- Kafka 3.x for messaging
- Docker and Docker Compose
- Kubernetes (for production)

**External Service Dependencies:**
- Razorpay account and API keys
- SMS gateway account
- Google Maps API key
- AWS S3 bucket or equivalent
- Domain and SSL certificates

**Team Dependencies:**
- Backend developers (6-8)
- DevOps engineer (1-2)
- Database administrator (1)
- QA engineers (2-3)

### 6.2 Development Phases

**Phase 1: Foundation (3 weeks)**
- Setup development environment
- Configure Spring Cloud infrastructure
- Implement auth-service
- Setup API Gateway
- Database schemas and migrations
- Basic CI/CD pipeline

**Phase 2: Core Services (4 weeks)**
- User service implementation
- Worker service basics
- Service catalog
- Basic job creation and assignment
- Redis integration

**Phase 3: Business Logic (4 weeks)**
- Complete job state machine
- Worker assignment algorithm
- Pricing service with surge logic
- Notification service
- Rating service

**Phase 4: Payment & Polish (3 weeks)**
- Payment service with Razorpay
- Wallet management
- Dispute service
- Admin service basics
- End-to-end testing

**Phase 5: Production Readiness (2 weeks)**
- Performance optimization
- Security hardening
- Monitoring setup
- Documentation
- Deployment preparation

## 7. Testing Strategy

### 7.1 Unit Testing
- Target: 80% code coverage minimum
- Framework: JUnit 5 + Mockito
- Focus on business logic and algorithms
- Mock external dependencies

### 7.2 Integration Testing
- Framework: Spring Boot Test + Testcontainers
- Test database operations
- Service-to-service communication
- Kafka message flows
- External API integration

### 7.3 End-to-End Testing
- Complete user journeys
- Job lifecycle flows
- Payment scenarios
- Error scenarios

### 7.4 Performance Testing
- Tool: JMeter/Gatling
- Scenarios:
  - 1000 concurrent job creations
  - 5000 concurrent API requests
  - Worker assignment under load
  - Payment processing throughput

### 7.5 Security Testing
- OWASP Top 10 compliance
- Penetration testing
- API security testing
- Data encryption verification

## 8. Deployment Considerations

### 8.1 Environment Strategy
- Development: Docker Compose on local
- Staging: Kubernetes on cloud
- Production: Kubernetes with auto-scaling

### 8.2 Infrastructure Requirements

**Per Service:**
- CPU: 2-4 cores
- Memory: 2-4 GB
- Storage: 20 GB

**Databases:**
- PostgreSQL: High-performance SSD, 100+ IOPS
- Redis: In-memory, 4-8 GB
- Kafka: 3 broker minimum, 50 GB storage

### 8.3 Deployment Process
1. Blue-green deployment strategy
2. Database migration before deployment
3. Canary releases for critical services
4. Automated rollback on failure
5. Health checks and readiness probes

### 8.4 Scaling Strategy
- Horizontal scaling for stateless services
- Database read replicas for read-heavy operations
- Redis cluster for caching layer
- Kafka partitioning for throughput

## 9. Monitoring & Observability

### 9.1 Logging
- Framework: SLF4J + Logback
- Format: JSON structured logging
- Aggregation: ELK Stack (Elasticsearch, Logstash, Kibana)
- Log levels: ERROR, WARN, INFO, DEBUG
- Correlation ID for request tracing

### 9.2 Metrics
- Framework: Micrometer
- Backend: Prometheus + Grafana
- Key metrics:
  - API response times
  - Error rates
  - Database connection pools
  - Cache hit rates
  - Business metrics (jobs, payments, etc.)

### 9.3 Distributed Tracing
- Framework: Spring Cloud Sleuth
- Backend: Zipkin/Jaeger
- Trace all requests across services
- Performance bottleneck identification

### 9.4 Alerting
- Critical alerts:
  - Service down
  - High error rate (>1%)
  - Payment failures
  - Database connection issues
- Warning alerts:
  - High latency (>500ms p95)
  - Memory usage >80%
  - Disk usage >70%

### 9.5 Health Checks
- Endpoint: `/actuator/health`
- Database connectivity
- Redis connectivity
- Kafka connectivity
- External service availability

## 10. Security Considerations

### 10.1 Authentication & Authorization
- JWT tokens with RSA256 signing
- Token expiry: 1 hour (access), 7 days (refresh)
- Role-based access control (RBAC)
- API key for service-to-service communication

### 10.2 Data Protection
- Encryption at rest for sensitive data
- TLS 1.3 for all communications
- PCI DSS compliance for payment data
- GDPR compliance for user data
- Data masking in logs

### 10.3 API Security
- Rate limiting per user/IP
- Input validation and sanitization
- SQL injection prevention
- XSS/CSRF protection
- API versioning for backward compatibility

### 10.4 Infrastructure Security
- Network segmentation
- Firewall rules
- Regular security updates
- Container scanning
- Secrets management (Vault/K8s Secrets)

### 10.5 Compliance & Auditing
- All state changes logged
- User action audit trail
- Payment transaction logs
- Data retention policies
- Regular security audits

## 11. Risk Assessment

### 11.1 Technical Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Service downtime | High | Medium | Multi-region deployment, auto-scaling, circuit breakers |
| Data loss | High | Low | Regular backups, database replication, disaster recovery |
| Performance degradation | Medium | Medium | Caching, database optimization, load testing |
| Security breach | High | Low | Regular security audits, penetration testing, encryption |
| Third-party service failure | Medium | Medium | Fallback mechanisms, multiple providers, retry logic |

### 11.2 Business Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Low worker availability | High | Medium | Incentive programs, dynamic pricing, worker recruitment |
| Payment fraud | Medium | Low | Fraud detection, verification, limits |
| Poor service quality | Medium | Medium | Ratings, training, quality checks |
| Regulatory compliance | High | Low | Legal review, compliance monitoring |

### 11.3 Operational Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Rapid scaling needs | Medium | High | Auto-scaling, cloud infrastructure, monitoring |
| Knowledge transfer | Medium | Medium | Documentation, training, pair programming |
| Deployment failures | Low | Medium | Automated testing, staged rollouts, rollback procedures |

## 12. Open Questions

1. **Multi-language Support**: Should the platform support regional languages from day one? This impacts notification templates, service descriptions, and API responses.

2. **Pricing Model Flexibility**: Should we support subscription models or package deals in addition to per-job pricing?

3. **Worker Incentives**: What incentive structure should we implement to ensure worker availability during peak hours?

4. **Geographic Expansion**: Should the architecture support multi-country operations from the start?

5. **Insurance Integration**: Should we integrate with insurance providers for job coverage and liability?

6. **Background Verification**: Should we integrate with third-party background check services or handle manually?

7. **Offline Support**: Should the worker app support offline mode for areas with poor connectivity?

8. **Dynamic Routing**: Should we implement real-time route optimization for workers handling multiple jobs?

9. **Customer Support**: Should we build an integrated customer support system or use third-party tools?

10. **Analytics Requirements**: What level of business intelligence and reporting is needed from day one?

These questions should be addressed with stakeholders before finalizing the implementation approach.