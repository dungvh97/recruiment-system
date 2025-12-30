# Candidate Matching Service

Spring Batch service that analyzes active candidates and finds the top 3 best matching jobs for each one.

## Features

- **Spring Batch Job**: Processes candidates in chunks of 20
- **Matching Algorithm**: Calculates match scores based on skills, experience, and job level
- **Multi-Output**: Writes to Oracle DB, Kafka, and optionally Elasticsearch
- **Fault Tolerance**: Skip logic and retry mechanism with Resilience4j
- **REST API**: Trigger jobs via REST endpoints

## Matching Algorithm

The matching score is calculated as follows:

- **+10 points** for each matching skill
- **+20 points** if job level equals candidate level (if implemented)
- **+5 points** if candidate has ≥ required experience
- Only considers jobs created in the **last 30 days**

Returns **top 3 highest-score jobs** for each candidate.

## Architecture

```
candidate-matching-service/
 ├─ config/          # Configuration classes (Kafka, Resilience4j)
 ├─ batch/
 │   ├─ reader/      # CandidateItemReader (JpaPagingItemReader)
 │   ├─ processor/   # CandidateMatchingProcessor (matching logic)
 │   ├─ writer/      # RecommendationItemWriter (DB + Kafka)
 │   └─ job/         # CandidateMatchingJobConfig
 ├─ kafka/           # Kafka producer for recommendation events
 ├─ elastic/         # Elasticsearch integration (optional)
 ├─ controller/      # REST endpoints to trigger jobs
 ├─ service/         # JobTriggerService
 ├─ repository/      # JPA repositories
 ├─ entity/          # Candidate, Job, Recommendation entities
 └─ dto/             # Data transfer objects
```

## Prerequisites

- Java 17
- Oracle Database 12c+
- Kafka (for event publishing)
- Elasticsearch (optional)

## Configuration

Update `application.yml` with your database and Kafka settings:

```yaml
spring:
  datasource:
    url: jdbc:oracle:thin:@localhost:1521:XE
    username: your_username
    password: your_password

kafka:
  bootstrap-servers: localhost:9092
```

## Database Setup

Run the SQL schema script to create tables:

```bash
sqlplus user/password@database @infrastructure/oracle-schema.sql
```

## Running the Service

### Build

```bash
mvn clean package
```

### Run

```bash
java -jar target/candidate-matching-service-0.0.1-SNAPSHOT.jar
```

### Docker

```bash
docker build -t candidate-matching-service .
docker run -p 8085:8085 candidate-matching-service
```

## API Endpoints

### Trigger Job

```bash
POST /api/v1/jobs/candidate-matching/trigger
```

Response:
```json
{
  "jobId": "candidateMatchingJob",
  "executionId": 1,
  "status": "COMPLETED",
  "startTime": "2024-01-15T10:30:00"
}
```

### Get Job Status

```bash
GET /api/v1/jobs/candidate-matching/status
```

## Batch Job Details

- **Chunk Size**: 20 candidates per chunk
- **Fault Tolerance**: Skips exceptions, retries up to 3 times
- **Retry Logic**: Resilience4j for DB connection retries

## Kafka Events

The service publishes `recommendation.created` events to Kafka with the following structure:

```json
{
  "recommendationId": "uuid",
  "candidateId": "uuid",
  "jobId": "uuid",
  "matchScore": 45,
  "rank": 1,
  "matchingReasons": "{\"totalScore\":45,\"reasons\":[...]}",
  "createdAt": "2024-01-15T10:30:00Z"
}
```

## Notes

- The service reads from the same database as other services (shared schema)
- Recommendations are stored in the `recommendations` table
- Existing recommendations for a candidate are deleted before creating new ones
- The job can be triggered multiple times (each run creates new recommendations)

