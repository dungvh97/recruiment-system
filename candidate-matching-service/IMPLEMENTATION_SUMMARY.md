# Candidate Matching Service - Implementation Summary

## ✅ Completed Deliverables

### 1️⃣ CandidateMatchingJobConfig.java
**Location**: `src/main/java/com/recruit/matching/batch/job/CandidateMatchingJobConfig.java`

- ✅ `@EnableBatchProcessing` annotation
- ✅ Job and Step configuration
- ✅ Chunk size: 20
- ✅ Fault tolerance with skip logic (skip limit: 100)
- ✅ Retry configuration (retry limit: 3)
- ✅ Integrated with Reader, Processor, and Writer

### 2️⃣ Candidate Reader
**Location**: `src/main/java/com/recruit/matching/batch/reader/CandidateItemReader.java`

- ✅ Uses `JpaPagingItemReader`
- ✅ Query: `SELECT * FROM CANDIDATES WHERE STATUS = 'ACTIVE'`
- ✅ Page size: 20 (matches chunk size)

### 3️⃣ Matching Processor
**Location**: `src/main/java/com/recruit/matching/batch/processor/CandidateMatchingProcessor.java`

- ✅ Loads jobs created in last 30 days
- ✅ Computes match score using algorithm:
  - +10 for each matching skill
  - +20 if job level equals candidate level (commented for future implementation)
  - +5 if candidate has ≥ required experience
- ✅ Sorts jobs by score (descending)
- ✅ Selects top 3 jobs
- ✅ Builds Recommendation objects with rank (1, 2, 3)

### 4️⃣ Recommendation Writer
**Location**: `src/main/java/com/recruit/matching/batch/writer/RecommendationItemWriter.java`

- ✅ Writes to Oracle Database (RECOMMENDATION table)
- ✅ Sends Kafka events (`recommendation.created`)
- ✅ Deletes existing recommendations before creating new ones
- ✅ Error handling for Kafka failures (continues processing)

### 5️⃣ Kafka Producer
**Location**: `src/main/java/com/recruit/matching/kafka/RecommendationEventProducer.java`

- ✅ Sends `recommendation.created` events
- ✅ Event includes: recommendationId, candidateId, jobId, matchScore, rank, matchingReasons, createdAt
- ✅ Configured in `KafkaConfig.java`

### 6️⃣ JPA Entities
**Location**: `src/main/java/com/recruit/matching/entity/`

- ✅ **Candidate.java**: Includes status, skills, yearsOfExperience, jobPreferences
- ✅ **Job.java**: Includes requiredSkills, jobLevel, requiredExperience, createdAt
- ✅ **Recommendation.java**: Stores top 3 recommendations with match scores

### 7️⃣ Repository Interfaces
**Location**: `src/main/java/com/recruit/matching/repository/`

- ✅ `CandidateRepository`: Query for active candidates
- ✅ `JobRepository`: Query for recent published jobs (last 30 days)
- ✅ `RecommendationRepository`: CRUD operations with deleteByCandidateId

### 8️⃣ SQL Schema
**Location**: `infrastructure/oracle-schema.sql`

- ✅ Creates CANDIDATES table with all required fields
- ✅ Creates JOBS table with requiredSkills, jobLevel, requiredExperience
- ✅ Creates RECOMMENDATIONS table with matchScore, rank
- ✅ Includes indexes for performance
- ✅ Includes sample data for testing

### 9️⃣ Matching Algorithm Code
**Location**: `CandidateMatchingProcessor.java` (calculateMatchScore method)

- ✅ Skill matching: Parses comma-separated skills, case-insensitive comparison
- ✅ Experience matching: Checks if candidate experience >= required experience
- ✅ Score calculation with detailed reasons
- ✅ JSON output for matching reasons

### 🔟 REST Controller (Job Trigger)
**Location**: `src/main/java/com/recruit/matching/controller/JobTriggerController.java`

- ✅ `POST /api/v1/jobs/candidate-matching/trigger` - Triggers the batch job
- ✅ `GET /api/v1/jobs/candidate-matching/status` - Gets last job execution status

## Additional Components

### Configuration Files
- ✅ `application.yml`: Oracle DB, Kafka, Spring Batch, Resilience4j configuration
- ✅ `KafkaConfig.java`: Kafka producer factory configuration
- ✅ `Resilience4jConfig.java`: Retry configuration for DB operations
- ✅ `AppConfig.java`: ObjectMapper bean configuration

### Service Layer
- ✅ `JobTriggerService.java`: Service to trigger jobs and query execution status

### Infrastructure
- ✅ `Dockerfile`: Multi-stage build for containerization
- ✅ `logback-spring.xml`: Logging configuration
- ✅ `README.md`: Complete documentation

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│              REST Controller (JobTriggerController)      │
│                    /api/v1/jobs/*                        │
└──────────────────────┬──────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────┐
│              Spring Batch Job                            │
│         (CandidateMatchingJobConfig)                      │
└──────────────────────┬──────────────────────────────────┘
                       │
        ┌──────────────┼──────────────┐
        ▼              ▼              ▼
┌─────────────┐  ┌─────────────┐  ┌─────────────┐
│   Reader    │  │  Processor   │  │   Writer    │
│ (JpaPaging) │→ │  (Matching)  │→ │ (DB+Kafka)  │
└─────────────┘  └─────────────┘  └─────────────┘
        │              │              │
        ▼              ▼              ▼
┌─────────────┐  ┌─────────────┐  ┌─────────────┐
│  Candidate  │  │     Job     │  │Recommendation│
│ Repository  │  │  Repository  │  │  Repository  │
└─────────────┘  └─────────────┘  └─────────────┘
                                          │
                                          ▼
                              ┌─────────────────────┐
                              │  Kafka Producer     │
                              │ (recommendation.    │
                              │   created events)   │
                              └─────────────────────┘
```

## Key Features

1. **Chunk Processing**: Processes 20 candidates per chunk
2. **Fault Tolerance**: Skips exceptions, retries up to 3 times
3. **Resilience4j**: DB connection retry logic
4. **Kafka Integration**: Publishes recommendation events
5. **Oracle Database**: Full schema with indexes
6. **REST API**: Trigger jobs via HTTP endpoints

## Matching Algorithm Details

```java
Score Calculation:
- Matching Skills: +10 points per skill
- Experience Match: +5 points if candidate.experience >= job.requiredExperience
- Job Level Match: +20 points (if candidate level field is added)

Filtering:
- Only jobs created in last 30 days
- Only PUBLISHED jobs
- Only candidates with ACTIVE status

Output:
- Top 3 jobs per candidate
- Ranked 1, 2, 3
- Match score and reasons stored
```

## Next Steps (Optional Enhancements)

1. **Elasticsearch Integration**: Uncomment and implement in RecommendationItemWriter
2. **Candidate Level Field**: Add level enum to Candidate entity for job level matching
3. **Job Preferences**: Implement job preferences matching logic
4. **Monitoring**: Add metrics and monitoring endpoints
5. **Scheduling**: Add @Scheduled annotation for automatic job runs

## Testing

To test the service:

1. **Setup Database**: Run `oracle-schema.sql`
2. **Start Services**: Kafka, Oracle DB
3. **Build**: `mvn clean package`
4. **Run**: `java -jar target/candidate-matching-service-*.jar`
5. **Trigger Job**: `POST http://localhost:8085/api/v1/jobs/candidate-matching/trigger`
6. **Check Status**: `GET http://localhost:8085/api/v1/jobs/candidate-matching/status`

## Notes

- The service uses UUID as primary keys (as required)
- All code follows clean code principles with comments
- Uses Java 17 and Spring Boot 3.1.4
- Lombok is used throughout for boilerplate reduction
- MapStruct is available for DTO mapping (if needed)

