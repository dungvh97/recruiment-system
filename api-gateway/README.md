# API Gateway Service

Spring Cloud Gateway implementation for the Recruitment Platform microservices architecture.

## Features

- **Service Discovery**: Integrated with Eureka for automatic service discovery
- **JWT Authentication**: Validates JWT tokens and forwards user information to downstream services
- **Load Balancing**: Automatic load balancing across multiple service instances
- **Circuit Breaker**: Resilience4j circuit breaker for fault tolerance
- **Rate Limiting**: Redis-based rate limiting per user/IP
- **CORS Support**: Configured CORS for cross-origin requests
- **Fallback Responses**: Graceful error handling when services are unavailable

## Configuration

### Routes

The gateway routes requests to the following services:

- **User Service**: `/api/users/**` (port 8081)
- **Candidate Service**: `/api/candidates/**` (port 8082)
- **Job Service**: `/api/jobs/**` (port 8083)
- **Application Service**: `/api/applications/**` (port 8084)
- **Notification Service**: `/api/notifications/**` (port 8085)

### Public Endpoints

The following endpoints don't require authentication:
- `POST /api/users/register`
- `POST /api/users/login`
- `/actuator/**` (health checks)

All other endpoints require a valid JWT token in the `Authorization` header:
```
Authorization: Bearer <JWT_TOKEN>
```

## Running the Service

### Using Docker Compose

The API Gateway is included in the main `docker-compose.yml`:

```bash
docker-compose up api-gateway
```

### Standalone

1. Build the project:
```bash
mvn clean package
```

2. Run the application:
```bash
java -jar target/api-gateway-0.0.1-SNAPSHOT.jar
```

The gateway will start on port **8080** by default.

## Environment Variables

- `SERVER_PORT`: Port for the gateway (default: 8080)
- `JWT_SECRET`: Secret key for JWT validation (must match User Service secret)
- `SPRING_PROFILES_ACTIVE`: Active profile (default: prod)

## Health Check

Check gateway health:
```bash
curl http://localhost:8080/actuator/health
```

## Example Usage

### Create Candidate Profile (with JWT)

```bash
curl -X POST http://localhost:8080/api/candidates \
  -H "Authorization: Bearer <YOUR_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-123",
    "name": "John Doe",
    "email": "john.doe@example.com",
    "skills": "Java, Spring Boot"
  }'
```

### User Registration (no auth required)

```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john@example.com",
    "password": "password123",
    "role": "JOB_SEEKER"
  }'
```

## Architecture

```
Client → API Gateway (8080) → Eureka → Microservice
                ↓
         JWT Validation
                ↓
         Rate Limiting
                ↓
      Circuit Breaker
                ↓
      Load Balancing
```

## Monitoring

- Health: `http://localhost:8080/actuator/health`
- Gateway Routes: `http://localhost:8080/actuator/gateway/routes`
- Metrics: `http://localhost:8080/actuator/metrics`

## Troubleshooting

1. **Service not found**: Ensure services are registered with Eureka
2. **JWT validation fails**: Verify JWT_SECRET matches User Service secret
3. **Rate limit exceeded**: Check Redis connection and rate limit configuration
4. **Circuit breaker open**: Service may be down or experiencing high error rate

