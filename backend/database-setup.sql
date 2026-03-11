-- ============================================
-- Hospital Management System - Database Setup
-- ============================================

-- 1. Create Database (run this as postgres superuser)
-- CREATE DATABASE hms_db;

-- 2. Create User (run this as postgres superuser)
-- CREATE USER hmsadmin WITH PASSWORD 'hms123';
-- GRANT ALL PRIVILEGES ON DATABASE hms_db TO hmsadmin;

-- 3. Connect to hms_db database and run the following:

-- Create schema
CREATE SCHEMA IF NOT EXISTS hms;

-- Grant privileges to hmsadmin
GRANT ALL ON SCHEMA hms TO hmsadmin;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA hms TO hmsadmin;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA hms TO hmsadmin;

-- Set default privileges for future tables
ALTER DEFAULT PRIVILEGES IN SCHEMA hms GRANT ALL ON TABLES TO hmsadmin;
ALTER DEFAULT PRIVILEGES IN SCHEMA hms GRANT ALL ON SEQUENCES TO hmsadmin;

-- Set search path
ALTER DATABASE hms_db SET search_path TO hms, public;

-- Verify schema exists
SELECT schema_name FROM information_schema.schemata WHERE schema_name = 'hms';

-- ============================================
-- Notes:
-- ============================================
-- 1. Run this script as postgres superuser first
-- 2. Then start your Spring Boot application
-- 3. Hibernate will auto-create all tables in the 'hms' schema
-- 4. The application uses ddl-auto: update, so tables are created automatically
-- ============================================
