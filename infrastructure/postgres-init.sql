-- Initialize schemas for all services
CREATE SCHEMA IF NOT EXISTS user_schema;
CREATE SCHEMA IF NOT EXISTS candidate_schema;
CREATE SCHEMA IF NOT EXISTS job_schema;
CREATE SCHEMA IF NOT EXISTS application_schema;
CREATE SCHEMA IF NOT EXISTS notification_schema;

-- Grant permissions
GRANT ALL PRIVILEGES ON SCHEMA user_schema TO postgres;
GRANT ALL PRIVILEGES ON SCHEMA candidate_schema TO postgres;
GRANT ALL PRIVILEGES ON SCHEMA job_schema TO postgres;
GRANT ALL PRIVILEGES ON SCHEMA application_schema TO postgres;
GRANT ALL PRIVILEGES ON SCHEMA notification_schema TO postgres;

