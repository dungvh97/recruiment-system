-- Oracle SQL Schema for Candidate Matching Service
-- Creates tables for Candidate, Job, and Recommendation entities

-- ============================================
-- CANDIDATES Table
-- ============================================
CREATE TABLE candidates (
    id RAW(16) PRIMARY KEY,
    user_id VARCHAR2(255) NOT NULL,
    name VARCHAR2(255) NOT NULL,
    email VARCHAR2(255) NOT NULL,
    skills CLOB,
    status VARCHAR2(20) NOT NULL CHECK (status IN ('ACTIVE', 'INACTIVE', 'ARCHIVED')),
    years_of_experience NUMBER(3),
    job_preferences CLOB,
    avatar_url VARCHAR2(500),
    cv_url VARCHAR2(500),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Index for active candidates query
CREATE INDEX idx_candidates_status ON candidates(status);
CREATE INDEX idx_candidates_created_at ON candidates(created_at);

-- ============================================
-- JOBS Table
-- ============================================
CREATE TABLE jobs (
    id RAW(16) PRIMARY KEY,
    title VARCHAR2(255) NOT NULL,
    company_id VARCHAR2(255) NOT NULL,
    description CLOB,
    location VARCHAR2(255) NOT NULL,
    required_skills CLOB,
    job_level VARCHAR2(20) NOT NULL CHECK (job_level IN ('ENTRY', 'JUNIOR', 'MID', 'SENIOR', 'LEAD', 'PRINCIPAL')),
    required_experience NUMBER(3) NOT NULL,
    salary_min NUMBER(10, 2),
    salary_max NUMBER(10, 2),
    status VARCHAR2(20) NOT NULL CHECK (status IN ('DRAFT', 'PUBLISHED', 'CLOSED', 'CANCELLED')),
    image_url VARCHAR2(500),
    vacancy_count NUMBER(5),
    applied_count NUMBER(5),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    closed_at TIMESTAMP WITH TIME ZONE
);

-- Indexes for job queries
CREATE INDEX idx_jobs_status ON jobs(status);
CREATE INDEX idx_jobs_created_at ON jobs(created_at);
CREATE INDEX idx_jobs_status_created_at ON jobs(status, created_at);

-- ============================================
-- RECOMMENDATIONS Table
-- ============================================
CREATE TABLE recommendations (
    id RAW(16) PRIMARY KEY,
    candidate_id RAW(16) NOT NULL,
    job_id RAW(16) NOT NULL,
    match_score NUMBER(10) NOT NULL,
    rank NUMBER(1) NOT NULL CHECK (rank IN (1, 2, 3)),
    matching_reasons CLOB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_recommendation_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id),
    CONSTRAINT fk_recommendation_job FOREIGN KEY (job_id) REFERENCES jobs(id),
    CONSTRAINT uk_candidate_rank UNIQUE (candidate_id, rank)
);

-- Indexes for recommendation queries
CREATE INDEX idx_recommendations_candidate_id ON recommendations(candidate_id);
CREATE INDEX idx_recommendations_job_id ON recommendations(job_id);
CREATE INDEX idx_recommendations_match_score ON recommendations(match_score DESC);

-- ============================================
-- Sample Data (Optional - for testing)
-- ============================================
-- Insert sample candidates
INSERT INTO candidates (id, user_id, name, email, skills, status, years_of_experience, created_at)
VALUES (
    SYS_GUID(),
    'user-001',
    'John Doe',
    'john.doe@example.com',
    'Java, Spring Boot, PostgreSQL, REST API',
    'ACTIVE',
    5,
    CURRENT_TIMESTAMP
);

INSERT INTO candidates (id, user_id, name, email, skills, status, years_of_experience, created_at)
VALUES (
    SYS_GUID(),
    'user-002',
    'Jane Smith',
    'jane.smith@example.com',
    'Python, Django, MySQL, Docker',
    'ACTIVE',
    3,
    CURRENT_TIMESTAMP
);

-- Insert sample jobs
INSERT INTO jobs (id, title, company_id, description, location, required_skills, job_level, required_experience, status, created_at)
VALUES (
    SYS_GUID(),
    'Senior Java Developer',
    'company-001',
    'Looking for experienced Java developer',
    'Remote',
    'Java, Spring Boot, PostgreSQL, REST API, Microservices',
    'SENIOR',
    5,
    'PUBLISHED',
    CURRENT_TIMESTAMP
);

INSERT INTO jobs (id, title, company_id, description, location, required_skills, job_level, required_experience, status, created_at)
VALUES (
    SYS_GUID(),
    'Python Backend Developer',
    'company-002',
    'Python developer with Django experience',
    'New York',
    'Python, Django, MySQL, Docker, REST API',
    'MID',
    3,
    'PUBLISHED',
    CURRENT_TIMESTAMP
);

COMMIT;

