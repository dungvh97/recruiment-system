# Testing Guide - Recruitment Platform

This guide provides step-by-step instructions for deploying and testing the recruitment platform locally, including detailed API flows for the main use cases.

---

## Table of Contents

1. [Local Deployment](#1-local-deployment)
2. [Main Flow 1: User Registration and Profile Setup](#2-main-flow-1-user-registration-and-profile-setup)
3. [Main Flow 2: Create Job Posting](#3-main-flow-2-create-job-posting)
4. [Main Flow 3: Apply for Job](#4-main-flow-3-apply-for-job)
5. [Verification and Monitoring](#5-verification-and-monitoring)

---

## 1. Local Deployment

### Prerequisites

- Docker and Docker Compose installed
- At least 8GB RAM available
- Ports available: 8080, 8081-8085, 5432, 6379, 8761, 9000, 9001, 9092, 2181

### Step-by-Step Deployment

#### Step 1: Clone and Navigate to Project

```bash
cd recruitment-platform
```

#### Step 2: Start Infrastructure Services

Start all services using Docker Compose:

```bash
docker-compose up -d
```

This command will start:
- **Eureka** (Service Discovery) - Port 8761
- **PostgreSQL** (Database) - Port 5432
- **Redis** (Caching/Rate Limiting) - Port 6379
- **MinIO** (File Storage) - Ports 9000, 9001
- **Zookeeper** - Port 2181
- **Kafka** - Port 9092
- **API Gateway** - Port 8080
- **User Service** - Port 8081
- **Candidate Service** - Port 8082
- **Job Service** - Port 8083
- **Application Service** - Port 8084
- **Notification Service** - Port 8085

#### Step 3: Verify Services are Running

Check service status:

```bash
docker-compose ps
```

All services should show status as "Up" or "healthy".

#### Step 4: Check Service Health

**Eureka Dashboard:**
- Open browser: http://localhost:8761
- Verify all services are registered:
  - api-gateway
  - user-service
  - candidate-service
  - job-service
  - application-service
  - notification-service

**API Gateway Health:**
```bash
curl http://localhost:8080/actuator/health
```

**MinIO Console:**
- Open browser: http://localhost:9001
- Login: `admin` / `admin12345`

#### Step 5: Wait for Services to Initialize

Wait approximately 30-60 seconds for all services to:
- Connect to databases
- Register with Eureka
- Initialize Kafka consumers
- Complete health checks

---

## 2. Main Flow 1: User Registration and Profile Setup

This flow demonstrates how a new user (Job Seeker) registers, logs in, and creates their candidate profile.

### Flow Overview

```
Client → API Gateway → User Service → Database
                ↓
         Candidate Service → Database → Kafka Event
                ↓
         Notification Service (async)
```

### Step 1: Register New User

**API Endpoint:**
```http
POST http://localhost:8080/api/users/register
Content-Type: application/json
```

**Request Body:**
```json
{
  "username": "johndoe",
  "email": "john.doe@example.com",
  "password": "SecurePass123!",
  "role": "JOB_SEEKER"
}
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "email": "john.doe@example.com",
    "password": "SecurePass123!",
    "role": "JOB_SEEKER"
  }'
```

**Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "username": "johndoe",
  "email": "john.doe@example.com",
  "role": "JOB_SEEKER",
  "password": null
}
```

**What Happens:**
1. API Gateway receives request (no authentication required for registration)
2. Routes to User Service via Eureka service discovery
3. User Service validates input and creates user in PostgreSQL
4. Password is hashed before storage
5. Returns user DTO (password excluded)

---

### Step 2: Login

**API Endpoint:**
```http
POST http://localhost:8080/api/users/login
Content-Type: application/json
```

**Request Body:**
```json
{
  "usernameOrEmail": "john.doe@example.com",
  "password": "SecurePass123!"
}
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "usernameOrEmail": "john.doe@example.com",
    "password": "SecurePass123!"
  }'
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "username": "johndoe",
  "email": "john.doe@example.com",
  "role": "JOB_SEEKER"
}
```

**What Happens:**
1. API Gateway routes to User Service
2. User Service validates credentials
3. Generates JWT token (valid for 24 hours)
4. Returns token and user information
5. **Save the token** - you'll need it for subsequent requests

**Note:** Use the `token` value from the response in the `Authorization` header for authenticated requests:
```http
Authorization: Bearer <token>
```

---

### Step 3: Create Candidate Profile

**API Endpoint:**
```http
POST http://localhost:8080/api/candidates
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

**Request Body:**
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "name": "John Doe",
  "email": "john.doe@example.com",
  "skills": "Java, Spring Boot, PostgreSQL, Docker",
  "summary": "Experienced Java developer with 5 years in backend development",
  "avatarUrl": "https://example.com/avatar.jpg"
}
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/candidates \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..." \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "name": "John Doe",
    "email": "john.doe@example.com",
    "skills": "Java, Spring Boot, PostgreSQL, Docker",
    "summary": "Experienced Java developer with 5 years in backend development",
    "avatarUrl": "https://example.com/avatar.jpg"
  }'
```

**Response (200 OK):**
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "name": "John Doe",
  "email": "john.doe@example.com",
  "skills": "Java, Spring Boot, PostgreSQL, Docker",
  "summary": "Experienced Java developer with 5 years in backend development",
  "avatarUrl": "https://example.com/avatar.jpg",
  "createdAt": "2024-01-15T10:30:00Z"
}
```

**What Happens:**
1. API Gateway validates JWT token
2. Routes request to Candidate Service
3. Candidate Service creates profile in PostgreSQL
4. Emits `CandidateCreated` event to Kafka topic: `candidates.created`
5. Notification Service (async) consumes event and may send welcome notification

**Asynchronous Flow:**
- Notification Service listens to Kafka topic `candidates.created`
- Creates welcome notification for the candidate
- Stores notification in database
- Can trigger email notification (if configured)

---

## 3. Main Flow 2: Create Job Posting

This flow demonstrates how a recruiter creates a new job posting.

### Flow Overview

```
Client → API Gateway → User Service (auth) → Job Service → Database
                                                      ↓
                                              MinIO (file storage)
                                                      ↓
                                              Kafka Event
                                                      ↓
                                              Notification Service (async)
```

### Step 1: Register Recruiter (if not exists)

**API Endpoint:**
```http
POST http://localhost:8080/api/users/register
Content-Type: application/json
```

**Request Body:**
```json
{
  "username": "recruiter1",
  "email": "recruiter@company.com",
  "password": "RecruiterPass123!",
  "role": "RECRUITER"
}
```

**Response:** (Same format as Step 1 in Flow 1)

---

### Step 2: Login as Recruiter

**API Endpoint:**
```http
POST http://localhost:8080/api/users/login
Content-Type: application/json
```

**Request Body:**
```json
{
  "usernameOrEmail": "recruiter@company.com",
  "password": "RecruiterPass123!"
}
```

**Response:** (Save the JWT token for next step)

---

### Step 3: Create Job Posting

**API Endpoint:**
```http
POST http://localhost:8080/api/jobs
Authorization: Bearer <RECRUITER_JWT_TOKEN>
Content-Type: application/json
```

**Request Body:**
```json
{
  "companyId": "company-123",
  "title": "Senior Java Developer",
  "description": "We are looking for an experienced Java developer to join our team. Requirements: 5+ years experience with Spring Boot, PostgreSQL, and microservices architecture.",
  "location": "New York, NY",
  "salaryRange": "$100,000 - $150,000",
  "status": "PUBLISHED",
  "requirements": "Java, Spring Boot, PostgreSQL, Docker, Kubernetes",
  "jobType": "FULL_TIME"
}
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/jobs \
  -H "Authorization: Bearer <RECRUITER_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "companyId": "company-123",
    "title": "Senior Java Developer",
    "description": "We are looking for an experienced Java developer to join our team.",
    "location": "New York, NY",
    "salaryRange": "$100,000 - $150,000",
    "status": "PUBLISHED",
    "requirements": "Java, Spring Boot, PostgreSQL, Docker, Kubernetes",
    "jobType": "FULL_TIME"
  }'
```

**Response (200 OK):**
```json
{
  "id": "770e8400-e29b-41d4-a716-446655440002",
  "companyId": "company-123",
  "title": "Senior Java Developer",
  "description": "We are looking for an experienced Java developer to join our team.",
  "location": "New York, NY",
  "salaryRange": "$100,000 - $150,000",
  "status": "PUBLISHED",
  "requirements": "Java, Spring Boot, PostgreSQL, Docker, Kubernetes",
  "jobType": "FULL_TIME",
  "createdAt": "2024-01-15T11:00:00Z",
  "updatedAt": "2024-01-15T11:00:00Z"
}
```

**What Happens:**
1. API Gateway validates JWT token and checks user role (RECRUITER)
2. Routes request to Job Service via Eureka
3. Job Service validates job data
4. Stores job in PostgreSQL (job_schema)
5. If images provided, uploads to MinIO
6. Emits `JobCreated` event to Kafka topic: `jobs.created`
7. Notification Service (async) listens and may notify interested job seekers

**Asynchronous Flow:**
- Notification Service consumes `jobs.created` event
- Creates notifications for job seekers with matching preferences
- Stores notifications in database
- Can send email/in-app notifications

---

### Step 4: Search Jobs (Optional - Verify Job Creation)

**API Endpoint:**
```http
GET http://localhost:8080/api/jobs?status=PUBLISHED
```

**cURL Command:**
```bash
curl -X GET "http://localhost:8080/api/jobs?status=PUBLISHED" \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

**Response (200 OK):**
```json
[
  {
    "id": "770e8400-e29b-41d4-a716-446655440002",
    "companyId": "company-123",
    "title": "Senior Java Developer",
    "description": "We are looking for an experienced Java developer...",
    "location": "New York, NY",
    "salaryRange": "$100,000 - $150,000",
    "status": "PUBLISHED",
    "createdAt": "2024-01-15T11:00:00Z"
  }
]
```

---

## 4. Main Flow 3: Apply for Job

This flow demonstrates how a candidate applies for a job posting, involving multiple services.

### Flow Overview

```
Client → API Gateway → Application Service → Database
                ↓                              ↓
         Candidate Service (validate)    Kafka Event
                ↓                              ↓
         Job Service (validate)          Notification Service (async)
```

### Step 1: Get Job Details (Verify Job Exists)

**API Endpoint:**
```http
GET http://localhost:8080/api/jobs/{jobId}
Authorization: Bearer <CANDIDATE_JWT_TOKEN>
```

**cURL Command:**
```bash
curl -X GET "http://localhost:8080/api/jobs/770e8400-e29b-41d4-a716-446655440002" \
  -H "Authorization: Bearer <CANDIDATE_JWT_TOKEN>"
```

**Response (200 OK):**
```json
{
  "id": "770e8400-e29b-41d4-a716-446655440002",
  "companyId": "company-123",
  "title": "Senior Java Developer",
  "description": "We are looking for an experienced Java developer...",
  "location": "New York, NY",
  "salaryRange": "$100,000 - $150,000",
  "status": "PUBLISHED",
  "requirements": "Java, Spring Boot, PostgreSQL, Docker, Kubernetes",
  "jobType": "FULL_TIME",
  "createdAt": "2024-01-15T11:00:00Z"
}
```

---

### Step 2: Get Candidate Profile (Verify Candidate Exists)

**API Endpoint:**
```http
GET http://localhost:8080/api/candidates/{candidateId}
Authorization: Bearer <CANDIDATE_JWT_TOKEN>
```

**cURL Command:**
```bash
curl -X GET "http://localhost:8080/api/candidates/660e8400-e29b-41d4-a716-446655440001" \
  -H "Authorization: Bearer <CANDIDATE_JWT_TOKEN>"
```

**Response (200 OK):**
```json
{
  "id": "660e8400-e29b-41d4-a716-446655440001",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "name": "John Doe",
  "email": "john.doe@example.com",
  "skills": "Java, Spring Boot, PostgreSQL, Docker",
  "summary": "Experienced Java developer with 5 years in backend development",
  "avatarUrl": "https://example.com/avatar.jpg",
  "createdAt": "2024-01-15T10:30:00Z"
}
```

---

### Step 3: Create Application

**API Endpoint:**
```http
POST http://localhost:8080/api/applications
Authorization: Bearer <CANDIDATE_JWT_TOKEN>
Content-Type: application/json
```

**Request Body:**
```json
{
  "jobId": "770e8400-e29b-41d4-a716-446655440002",
  "candidateId": "660e8400-e29b-41d4-a716-446655440001",
  "status": "APPLIED",
  "coverLetter": "I am very interested in this position and believe my experience aligns well with your requirements.",
  "notes": "Available for immediate start"
}
```

**cURL Command:**
```bash
curl -X POST http://localhost:8080/api/applications \
  -H "Authorization: Bearer <CANDIDATE_JWT_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "jobId": "770e8400-e29b-41d4-a716-446655440002",
    "candidateId": "660e8400-e29b-41d4-a716-446655440001",
    "status": "APPLIED",
    "coverLetter": "I am very interested in this position and believe my experience aligns well with your requirements.",
    "notes": "Available for immediate start"
  }'
```

**Response (200 OK):**
```json
{
  "id": "880e8400-e29b-41d4-a716-446655440003",
  "jobId": "770e8400-e29b-41d4-a716-446655440002",
  "candidateId": "660e8400-e29b-41d4-a716-446655440001",
  "status": "APPLIED",
  "coverLetter": "I am very interested in this position and believe my experience aligns well with your requirements.",
  "notes": "Available for immediate start",
  "appliedAt": "2024-01-15T12:00:00Z",
  "viewedAt": null,
  "updatedAt": "2024-01-15T12:00:00Z"
}
```

**What Happens:**
1. API Gateway validates JWT token
2. Routes to Application Service
3. Application Service:
   - Validates job exists and is accepting applications
   - Validates candidate exists
   - Checks for duplicate applications
   - Creates application record with status `APPLIED`
   - Stores in PostgreSQL (application_schema)
   - Emits `ApplicationCreated` event to Kafka topic: `applications.created`
4. Notification Service (async) consumes event:
   - Creates notification for recruiter
   - Title: "New Application Received"
   - Message: "A new application has been submitted for your job posting"
   - Type: IN_APP
   - Stores notification in database
   - Can send email notification (if configured)

**Asynchronous Flow:**
- Notification Service listens to `applications.created` topic
- Creates and stores notification for recruiter
- Can trigger email/push notifications

---

### Step 4: View Application (Recruiter)

**API Endpoint:**
```http
GET http://localhost:8080/api/applications?jobId={jobId}
Authorization: Bearer <RECRUITER_JWT_TOKEN>
```

**cURL Command:**
```bash
curl -X GET "http://localhost:8080/api/applications?jobId=770e8400-e29b-41d4-a716-446655440002" \
  -H "Authorization: Bearer <RECRUITER_JWT_TOKEN>"
```

**Response (200 OK):**
```json
[
  {
    "id": "880e8400-e29b-41d4-a716-446655440003",
    "jobId": "770e8400-e29b-41d4-a716-446655440002",
    "candidateId": "660e8400-e29b-41d4-a716-446655440001",
    "status": "APPLIED",
    "coverLetter": "I am very interested in this position...",
    "appliedAt": "2024-01-15T12:00:00Z",
    "viewedAt": null
  }
]
```

---

### Step 5: Update Application Status (Recruiter Action)

**API Endpoint:**
```http
PUT http://localhost:8080/api/applications/{applicationId}/status?status=VIEWED
Authorization: Bearer <RECRUITER_JWT_TOKEN>
```

**cURL Command:**
```bash
curl -X PUT "http://localhost:8080/api/applications/880e8400-e29b-41d4-a716-446655440003/status?status=VIEWED" \
  -H "Authorization: Bearer <RECRUITER_JWT_TOKEN>"
```

**Response (200 OK):**
```json
{
  "id": "880e8400-e29b-41d4-a716-446655440002",
  "jobId": "770e8400-e29b-41d4-a716-446655440002",
  "candidateId": "660e8400-e29b-41d4-a716-446655440001",
  "status": "VIEWED",
  "appliedAt": "2024-01-15T12:00:00Z",
  "viewedAt": "2024-01-15T13:00:00Z",
  "updatedAt": "2024-01-15T13:00:00Z"
}
```

**Available Status Values:**
- `APPLIED` - Initial status when candidate applies
- `VIEWED` - Recruiter has viewed the application
- `SHORTLISTED` - Candidate is shortlisted
- `REJECTED` - Application is rejected
- `HIRED` - Candidate is hired
- `WITHDRAWN` - Candidate withdraws application

**What Happens:**
1. Application Service updates status
2. Sets `viewedAt` timestamp if status is VIEWED
3. Can emit `ApplicationStatusUpdated` event
4. Notification Service may notify candidate of status change

---

## 5. Verification and Monitoring

### Check Service Logs

View logs for a specific service:

```bash
docker-compose logs -f user-service
docker-compose logs -f candidate-service
docker-compose logs -f job-service
docker-compose logs -f application-service
docker-compose logs -f notification-service
docker-compose logs -f api-gateway
```

### Check Kafka Topics

Connect to Kafka container and list topics:

```bash
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list
```

### Check Database

Connect to PostgreSQL:

```bash
docker exec -it postgres psql -U postgres -d recruitment_db
```

List schemas:
```sql
\dn
```

Query applications:
```sql
SELECT * FROM application_schema.applications;
```

### Health Checks

Check all service health endpoints:

```bash
# API Gateway
curl http://localhost:8080/actuator/health

# User Service
curl http://localhost:8081/actuator/health

# Candidate Service
curl http://localhost:8082/actuator/health

# Job Service
curl http://localhost:8083/actuator/health

# Application Service
curl http://localhost:8084/actuator/health

# Notification Service
curl http://localhost:8085/actuator/health
```

### View Notifications

**Get Notifications for User:**
```http
GET http://localhost:8080/api/notifications?userId={userId}
Authorization: Bearer <JWT_TOKEN>
```

**Get Unread Count:**
```http
GET http://localhost:8080/api/notifications/{userId}/unread-count
Authorization: Bearer <JWT_TOKEN>
```

---

## Troubleshooting

### Services Not Starting

1. Check Docker resources (memory, CPU)
2. Verify ports are not in use:
   ```bash
   netstat -an | grep -E "8080|8081|8082|8083|8084|8085|5432|6379|8761"
   ```
3. Check Docker logs:
   ```bash
   docker-compose logs
   ```

### Authentication Errors

- Verify JWT token is valid and not expired
- Check token format: `Bearer <token>`
- Ensure user has correct role for the operation

### Service Discovery Issues

- Verify Eureka is running: http://localhost:8761
- Check service registration in Eureka dashboard
- Restart services if not registered:
  ```bash
  docker-compose restart user-service
  ```

### Database Connection Issues

- Verify PostgreSQL is healthy:
  ```bash
  docker-compose ps postgres
  ```
- Check database initialization:
  ```bash
  docker-compose logs postgres
  ```

---

## Cleanup

To stop all services:

```bash
docker-compose down
```

To stop and remove volumes (clears all data):

```bash
docker-compose down -v
```

---

## Summary

This testing guide covers:

1. **Local Deployment**: Complete setup using Docker Compose
2. **Flow 1**: User Registration → Login → Create Candidate Profile
3. **Flow 2**: Recruiter Registration → Login → Create Job Posting
4. **Flow 3**: Apply for Job → View Application → Update Status

Each flow includes:
- Complete API endpoint details
- Request/Response examples
- cURL commands for testing
- Explanation of what happens at each step
- Asynchronous event flows

Use this guide to test the complete recruitment platform functionality end-to-end.

