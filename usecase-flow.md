# Recruitment Platform - Main Use Case Flows

This document describes the main multi-service flows in the recruitment platform microservices architecture.

## Architecture Overview

The platform consists of the following services:
- **User Service** - Authentication and user management
- **Job Service** - Job posting and management
- **Candidate Service** - Candidate profile management
- **Application Service** - Job application management
- **Notification Service** - Notifications and messaging

**Infrastructure Components:**
- API Gateway (Eureka-based routing)
- PostgreSQL (per-service databases)
- Kafka (event-driven communication)
- Redis (caching and rate limiting)
- Elasticsearch (search functionality)
- MinIO (file storage)

---

## Flow 1: User Registration and Profile Setup

### Actors
- New User (Job Seeker or Recruiter)

### Flow Steps

1. **User Registration**
   - Client → API Gateway → User Service
   - `POST /api/users/register`
   - User Service creates user account with role (JOB_SEEKER, RECRUITER, ADMIN)
   - Returns user DTO (password excluded)

2. **User Login**
   - Client → API Gateway → User Service
   - `POST /api/users/login`
   - User Service validates credentials
   - Returns JWT token and user information

3. **Create Candidate Profile** (if Job Seeker)
   - Client → API Gateway → Candidate Service
   - `POST /api/candidates`
   - Candidate Service creates candidate profile linked to user
   - Emits `CandidateCreated` event to Kafka (topic: `candidates.created`)
   - Notification Service listens and may send welcome notification

### Services Involved
- User Service
- Candidate Service
- Notification Service (async via Kafka)

### Communication Pattern
- Synchronous: HTTP/REST for registration and profile creation
- Asynchronous: Kafka events for notifications

---

## Flow 2: Create Job Posting

### Actors
- Recruiter (authenticated user)

### Flow Steps

1. **Authenticate Recruiter**
   - Client includes JWT token in request
   - API Gateway validates token (via User Service or internal validation)

2. **Create Job Posting**
   - Client → API Gateway → Job Service
   - `POST /api/jobs`
   - Job Service:
     - Validates job data
     - Stores job in PostgreSQL (job_schema)
     - Uploads job images to MinIO (if provided)
     - Indexes job in Elasticsearch for search
     - Emits `JobCreated` event to Kafka (topic: `jobs.created`)

3. **Notification Trigger** (Async)
   - Notification Service listens to `jobs.created` topic
   - Creates notifications for interested job seekers (if preferences match)
   - Sends email/in-app notifications

### Services Involved
- User Service (authentication)
- Job Service
- Notification Service (async via Kafka)
- MinIO (file storage)
- Elasticsearch (search indexing)

### Communication Pattern
- Synchronous: HTTP/REST for job creation
- Asynchronous: Kafka events for notifications and search indexing

---

## Flow 3: Search Jobs

### Actors
- Job Seeker (authenticated or anonymous)

### Flow Steps

1. **Search Request**
   - Client → API Gateway → Job Service
   - `GET /api/jobs?title={title}&location={location}&status=PUBLISHED`
   - Job Service queries Elasticsearch for matching jobs
   - Returns filtered and ranked job results

2. **Get Job Details**
   - Client → API Gateway → Job Service
   - `GET /api/jobs/{id}`
   - Job Service retrieves full job details from PostgreSQL
   - Returns job DTO with all details

### Services Involved
- Job Service
- Elasticsearch (search)

### Communication Pattern
- Synchronous: HTTP/REST for search queries

---

## Flow 4: Apply for Job (Multi-Service Saga)

### Actors
- Job Seeker (Candidate)

### Flow Steps

1. **Validate Candidate**
   - Client → API Gateway → Candidate Service
   - `GET /api/candidates/{candidateId}`
   - Verifies candidate profile exists and is complete

2. **Validate Job**
   - Client → API Gateway → Job Service
   - `GET /api/jobs/{jobId}`
   - Verifies job exists and is still accepting applications

3. **Create Application** (Saga Pattern)
   - Client → API Gateway → Application Service
   - `POST /api/applications`
   - Application Service:
     - Checks if application already exists (prevents duplicates)
     - Creates application record with status `APPLIED`
     - Stores in PostgreSQL (application_schema)
     - Emits `ApplicationCreated` event to Kafka (topic: `applications.created`)

4. **Notification Flow** (Async)
   - Notification Service listens to `applications.created` topic
   - Creates notification for recruiter:
     - Title: "New Application Received"
     - Message: "A new application has been submitted for your job posting"
     - Type: IN_APP
   - Stores notification in database
   - Sends email notification (if configured)

5. **Update Application Status** (Recruiter Actions)
   - Recruiter → API Gateway → Application Service
   - `PUT /api/applications/{id}/status?status=VIEWED`
   - Application Service updates status (VIEWED, SHORTLISTED, REJECTED, HIRED)
   - Emits `ApplicationStatusUpdated` event (if implemented)
   - Notification Service notifies candidate of status change

### Services Involved
- Candidate Service (validation)
- Job Service (validation)
- Application Service (core logic)
- Notification Service (async via Kafka)

### Communication Pattern
- Synchronous: HTTP/REST for validation and application creation
- Asynchronous: Kafka events for notifications

### Saga Pattern
This flow uses a **Choreography Saga** pattern:
- Application Service emits events
- Notification Service reacts to events
- No central orchestrator needed for this flow

---

## Flow 5: View and Manage Applications

### Actors
- Recruiter or Candidate

### Flow Steps

1. **Get Applications by Job** (Recruiter View)
   - Recruiter → API Gateway → Application Service
   - `GET /api/applications?jobId={jobId}`
   - Application Service queries applications for specific job
   - Returns list of applications with candidate details

2. **Get Applications by Candidate** (Candidate View)
   - Candidate → API Gateway → Application Service
   - `GET /api/applications?candidateId={candidateId}`
   - Application Service queries applications for specific candidate
   - Returns list of applications with job details

3. **Update Application Status** (Recruiter Action)
   - Recruiter → API Gateway → Application Service
   - `PUT /api/applications/{id}/status?status={status}`
   - Application Service updates status
   - Sets `viewedAt` timestamp if status is VIEWED
   - Emits status change event (if implemented)

4. **Withdraw Application** (Candidate Action)
   - Candidate → API Gateway → Application Service
   - `PUT /api/applications/{id}/withdraw`
   - Application Service updates status to WITHDRAWN
   - Emits withdrawal event (if implemented)

### Services Involved
- Application Service
- Job Service (for job details in responses)
- Candidate Service (for candidate details in responses)

### Communication Pattern
- Synchronous: HTTP/REST for queries and updates

---

## Flow 6: Notification Management

### Actors
- Any authenticated user

### Flow Steps

1. **Get User Notifications**
   - User → API Gateway → Notification Service
   - `GET /api/notifications?userId={userId}&unreadOnly={true|false}`
   - Notification Service queries notifications from database
   - Returns list of notifications

2. **Get Unread Count**
   - User → API Gateway → Notification Service
   - `GET /api/notifications/{userId}/unread-count`
   - Notification Service counts unread notifications
   - Returns count

3. **Mark as Read**
   - User → API Gateway → Notification Service
   - `PUT /api/notifications/{id}/read`
   - Notification Service updates notification status to READ

4. **Event-Driven Notifications** (Background)
   - Notification Service listens to Kafka topics:
     - `applications.created` → Notify recruiter
     - `jobs.created` → Notify interested job seekers
     - `candidates.created` → Welcome notification
   - Creates and stores notifications in database
   - Sends email/push notifications (if configured)

### Services Involved
- Notification Service
- Other services (via Kafka events)

### Communication Pattern
- Synchronous: HTTP/REST for querying notifications
- Asynchronous: Kafka events for creating notifications

---

## Flow 7: Update Candidate Profile

### Actors
- Job Seeker (Candidate)

### Flow Steps

1. **Update Profile**
   - Candidate → API Gateway → Candidate Service
   - `PUT /api/candidates/{id}`
   - Candidate Service updates profile information
   - Updates skills, summary, avatar URL, etc.
   - Emits `CandidateUpdated` event to Kafka

2. **Upload CV** (if implemented)
   - Candidate → API Gateway → Candidate Service
   - `POST /api/candidates/{id}/cv`
   - Candidate Service uploads CV to MinIO
   - Updates candidate record with CV URL
   - Emits `CvUploaded` event to Kafka

### Services Involved
- Candidate Service
- MinIO (file storage)
- Notification Service (may react to update events)

### Communication Pattern
- Synchronous: HTTP/REST for updates
- Asynchronous: Kafka events for notifications

---

## Flow 8: Update Job Posting

### Actors
- Recruiter

### Flow Steps

1. **Update Job**
   - Recruiter → API Gateway → Job Service
   - `PUT /api/jobs/{id}`
   - Job Service updates job information
   - Updates Elasticsearch index
   - Emits `JobUpdated` event to Kafka (topic: `jobs.updated`)

2. **Close Job**
   - Recruiter → API Gateway → Job Service
   - `PUT /api/jobs/{id}` (with status=CLOSED)
   - Job Service updates job status
   - Emits `JobClosed` event to Kafka (topic: `jobs.closed`)
   - Notification Service may notify applicants

### Services Involved
- Job Service
- Elasticsearch (index update)
- Notification Service (async via Kafka)

### Communication Pattern
- Synchronous: HTTP/REST for updates
- Asynchronous: Kafka events for notifications

---

## Key Design Patterns

### 1. Service Communication
- **Synchronous**: HTTP/REST via API Gateway for immediate responses
- **Asynchronous**: Kafka events for decoupled, event-driven communication

### 2. Saga Pattern
- **Choreography**: Services emit events and react to events
- Used in: Application creation flow, job creation flow

### 3. Event-Driven Architecture
- Services publish events to Kafka topics
- Other services subscribe and react
- Enables loose coupling and scalability

### 4. Data Consistency
- Each service owns its database
- Eventual consistency via events
- Transaction boundaries within each service

### 5. API Gateway Pattern
- Single entry point for all clients
- Handles routing, authentication, load balancing
- Service discovery via Eureka

---

## Kafka Topics and Events

| Topic | Publisher | Consumers | Purpose |
|-------|-----------|-----------|---------|
| `jobs.created` | Job Service | Notification Service | Notify about new job postings |
| `jobs.updated` | Job Service | Notification Service, Elasticsearch | Job updates |
| `jobs.closed` | Job Service | Notification Service | Job closure notifications |
| `applications.created` | Application Service | Notification Service | Notify recruiter of new application |
| `candidates.created` | Candidate Service | Notification Service | Welcome notifications |
| `candidates.updated` | Candidate Service | Notification Service | Profile update notifications |

---

## Error Handling and Resilience

1. **Circuit Breaker**: Resilience4j for service-to-service calls
2. **Retry**: Automatic retry for transient failures
3. **Fallback**: Graceful degradation when services are unavailable
4. **Distributed Tracing**: Zipkin/Jaeger for request tracing across services
5. **Health Checks**: `/actuator/health` endpoints for monitoring

---

## Scalability Considerations

- Each service can be scaled independently (3 instances per service)
- Stateless services enable horizontal scaling
- Kafka provides message queuing for high throughput
- Redis caching reduces database load
- Elasticsearch handles search at scale

---

## Security Flow

1. **Authentication**: JWT tokens issued by User Service
2. **Authorization**: Role-based access control (JOB_SEEKER, RECRUITER, ADMIN)
3. **API Gateway**: Validates tokens before routing requests
4. **Service-to-Service**: Internal communication (can use service mesh or mutual TLS)

---

## Summary

The recruitment platform uses a microservices architecture with:
- **5 core services** handling distinct business domains
- **Event-driven communication** via Kafka for async operations
- **Synchronous REST APIs** for immediate responses
- **API Gateway** for unified access and routing
- **Distributed data storage** with service-owned databases
- **Scalable infrastructure** supporting multiple instances per service

Each flow demonstrates how multiple services collaborate to deliver end-to-end functionality while maintaining loose coupling and independent scalability.

