# API Gateway Implementation Status and Flow Documentation

## 1. API Gateway Implementation Status

**Status: IMPLEMENTED** ✅

### Current State:
- **Eureka Service Discovery**: ✅ Implemented
  - Eureka server is running (port 8761)
  - All microservices are registered with Eureka:
    - user-service (port 8081)
    - candidate-service (port 8082)
    - job-service (port 8083)
    - application-service (port 8084)
    - notification-service (port 8085)

- **API Gateway Service**: ✅ Implemented
  - Spring Cloud Gateway service created in `api-gateway/` directory
  - API Gateway service defined in `docker-compose.yml` (port 8080)
  - Integrated with Eureka for service discovery
  - JWT authentication filter implemented
  - Rate limiting and circuit breaker configured
  - Routes configured for all microservices

### Architecture Design (Planned):
According to the architecture documentation, the system is designed to use:
- **Spring Cloud Gateway** as the API Gateway
- **Eureka** for service discovery
- API Gateway should handle:
  - Request routing to microservices
  - Authentication/Authorization (JWT validation)
  - Load balancing across service instances
  - Rate limiting
  - Request/Response transformation
  - CORS handling
  - Centralized logging and tracing

---

## 2. How API Gateway Works with "Create Candidate Profile" Flow

### Overview
The API Gateway acts as a single entry point for all client requests, routing them to the appropriate microservices based on the request path and handling cross-cutting concerns like authentication.

### Flow: Create Candidate Profile

```
┌─────────┐         ┌──────────────┐         ┌──────────────────┐         ┌─────────────────┐
│ Client  │────────▶│ API Gateway  │────────▶│ Candidate Service│────────▶│   PostgreSQL    │
│ (Web/   │         │ (Port 8080)  │         │ (Port 8082)      │         │ (candidate_     │
│ Mobile) │         │              │         │                  │         │  schema)        │
└─────────┘         └──────────────┘         └──────────────────┘         └─────────────────┘
                                                       │
                                                       │ Emits Event
                                                       ▼
                                              ┌─────────────────┐
                                              │  Kafka Broker   │
                                              │  (Topic:        │
                                              │  candidates.    │
                                              │  created)       │
                                              └─────────────────┘
                                                       │
                                                       │ Consumes Event
                                                       ▼
                                              ┌──────────────────┐
                                              │ Notification      │
                                              │ Service           │
                                              │ (Port 8085)       │
                                              └──────────────────┘
```

### Step-by-Step Flow Details

#### Step 1: Client Request to API Gateway
**Request:**
```http
POST http://api-gateway:8080/api/candidates
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json

{
  "userId": "user-123",
  "name": "John Doe",
  "email": "john.doe@example.com",
  "skills": "Java, Spring Boot, PostgreSQL",
  "avatarUrl": "https://example.com/avatar.jpg"
}
```

**API Gateway Actions:**
1. **Request Validation**
   - Validates HTTP method (POST)
   - Checks Content-Type header
   - Validates request size (rate limiting)

2. **Authentication/Authorization**
   - Extracts JWT token from `Authorization` header
   - Validates token signature and expiration
   - Optionally calls User Service to verify token validity
   - Checks user role/permissions (if required)
   - If invalid/expired: Returns `401 Unauthorized`

3. **Service Discovery**
   - Queries Eureka for available instances of `candidate-service`
   - Uses load balancing algorithm (Round Robin, Least Connections, etc.)
   - Selects one healthy instance

4. **Request Routing**
   - Routes request to: `http://candidate-service:8082/api/candidates`
   - Preserves original headers (adds correlation ID for tracing)
   - Forwards JWT token to downstream service

#### Step 2: API Gateway → Candidate Service
**Routed Request:**
```http
POST http://candidate-service:8082/api/candidates
Authorization: Bearer <JWT_TOKEN>
X-Correlation-ID: <correlation-id>
Content-Type: application/json

{
  "userId": "user-123",
  "name": "John Doe",
  "email": "john.doe@example.com",
  "skills": "Java, Spring Boot, PostgreSQL",
  "avatarUrl": "https://example.com/avatar.jpg"
}
```

**Candidate Service Processing:**
1. **Controller Layer** (`CandidateController`)
   - Receives request at `POST /api/candidates`
   - Validates DTO using `@Valid` annotation
   - Calls `CandidateService.create(dto)`

2. **Service Layer** (`CandidateService`)
   - Maps DTO to Entity using `CandidateMapper`
   - Generates UUID for candidate ID
   - Sets `createdAt` timestamp
   - Saves to database via `CandidateRepository`

3. **Database Transaction**
   - Persists candidate record in PostgreSQL
   - Schema: `candidate_schema.candidates` table
   - Transaction commits

4. **Event Publishing** (if implemented)
   - Publishes `CandidateCreated` event to Kafka topic: `candidates.created`
   - Event payload:
     ```json
     {
       "eventType": "CandidateCreated",
       "candidateId": "uuid-here",
       "userId": "user-123",
       "name": "John Doe",
       "email": "john.doe@example.com",
       "timestamp": "2024-01-15T10:30:00Z"
     }
     ```

#### Step 3: Response Flow
**Candidate Service → API Gateway:**
```http
HTTP/1.1 200 OK
Content-Type: application/json

{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "userId": "user-123",
  "name": "John Doe",
  "email": "john.doe@example.com",
  "skills": "Java, Spring Boot, PostgreSQL",
  "avatarUrl": "https://example.com/avatar.jpg",
  "createdAt": "2024-01-15T10:30:00Z"
}
```

**API Gateway → Client:**
- Forwards response to client
- Adds response headers (CORS, tracing)
- Logs request/response for monitoring

#### Step 4: Asynchronous Notification (Background)
**Kafka Event Consumption:**
- Notification Service listens to `candidates.created` topic
- Creates welcome notification for the candidate
- Stores notification in database
- Sends email notification (if configured)

---

### API Gateway Configuration (Proposed)

#### Spring Cloud Gateway Routes Configuration
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: candidate-service
          uri: lb://candidate-service  # lb = load balanced via Eureka
          predicates:
            - Path=/api/candidates/**
          filters:
            - name: RequestRateLimiter
              args:
                redis-rate-limiter.replenishRate: 10
                redis-rate-limiter.burstCapacity: 20
            - name: CircuitBreaker
              args:
                name: candidateServiceCircuitBreaker
                fallbackUri: forward:/fallback/candidate
            - name: AddRequestHeader
              args:
                name: X-Correlation-ID
                value: ${random.uuid}
```

#### Authentication Filter
```java
@Component
public class JwtAuthenticationFilter implements GatewayFilter {
    
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String token = extractToken(exchange.getRequest());
        
        if (token == null || !validateToken(token)) {
            return unauthorized(exchange);
        }
        
        // Add user info to headers for downstream services
        exchange.getRequest().mutate()
            .header("X-User-Id", getUserIdFromToken(token))
            .header("X-User-Role", getUserRoleFromToken(token))
            .build();
        
        return chain.filter(exchange);
    }
}
```

---

### Benefits of API Gateway in This Flow

1. **Single Entry Point**
   - Clients only need to know one URL: `http://api-gateway:8080`
   - No need to know internal service ports or hostnames

2. **Security**
   - Centralized authentication/authorization
   - JWT validation happens once at the gateway
   - Downstream services can trust gateway-validated requests

3. **Load Balancing**
   - Automatically distributes requests across multiple instances
   - Supports horizontal scaling (e.g., 3 instances of candidate-service)

4. **Resilience**
   - Circuit breaker pattern prevents cascading failures
   - Retry logic for transient failures
   - Fallback responses when services are unavailable

5. **Observability**
   - Centralized request/response logging
   - Distributed tracing (correlation IDs)
   - Metrics collection (request rate, latency, errors)

6. **Rate Limiting**
   - Protects services from being overwhelmed
   - Per-user or per-IP rate limiting

7. **Request Transformation**
   - Can modify requests/responses before routing
   - Version management (e.g., `/v1/api/candidates`)

---

### Current Workaround (Without API Gateway)

Currently, clients must:
- Directly call services: `http://candidate-service:8082/api/candidates`
- Handle service discovery manually
- Implement authentication in each service
- Manage load balancing client-side

**This is not recommended for production** as it:
- Exposes internal service ports
- Duplicates authentication logic
- Makes it harder to scale and monitor
- Increases client complexity

---

### Implementation Checklist

✅ **All items completed!**

- [x] Create `api-gateway` Spring Boot project
- [x] Add Spring Cloud Gateway dependencies
- [x] Configure Eureka client for service discovery
- [x] Define route configurations for all services
- [x] Implement JWT authentication filter
- [x] Add rate limiting (Redis-based)
- [x] Configure circuit breaker (Resilience4j)
- [x] Add request/response logging
- [x] Configure CORS
- [x] Add health check endpoint
- [x] Update `docker-compose.yml` to include API Gateway service
- [x] Create Dockerfile for API Gateway
- [x] Add fallback controller for circuit breaker
- [x] Create README documentation

**Next Steps:**
- [ ] Update client applications to use API Gateway URL (http://localhost:8080)
- [ ] Test end-to-end flow with API Gateway
- [ ] Configure production JWT secret
- [ ] Set up monitoring and alerting

---

### Example API Gateway Service Structure

```
api-gateway/
├── pom.xml
├── src/
│   └── main/
│       ├── java/
│       │   └── com/recruit/gateway/
│       │       ├── GatewayApplication.java
│       │       ├── config/
│       │       │   ├── GatewayConfig.java
│       │       │   └── SecurityConfig.java
│       │       └── filter/
│       │           ├── JwtAuthenticationFilter.java
│       │           └── LoggingFilter.java
│       └── resources/
│           └── application.yml
└── Dockerfile
```

---

## Summary

The API Gateway is **not yet implemented** but is a critical component of the microservices architecture. When implemented, it will:

1. Route `POST /api/candidates` requests from clients to the Candidate Service
2. Handle authentication/authorization before routing
3. Provide load balancing across multiple Candidate Service instances
4. Add resilience patterns (circuit breaker, retry)
5. Enable centralized monitoring and logging
6. Protect services with rate limiting

The "Create Candidate Profile" flow will benefit from:
- Simplified client integration (single endpoint)
- Enhanced security (centralized auth)
- Better scalability (load balancing)
- Improved observability (centralized logging/tracing)
- Resilience to failures (circuit breakers, fallbacks)

