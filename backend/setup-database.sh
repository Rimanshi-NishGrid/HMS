#!/bin/bash

# Hospital Management System - Database Setup Script
# This script sets up the PostgreSQL database for HMS

set -e  # Exit on error

echo "=========================================="
echo "HMS Database Setup"
echo "=========================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check if PostgreSQL is installed
if ! command -v psql &> /dev/null; then
    echo -e "${RED}❌ PostgreSQL is not installed${NC}"
    echo "Please install PostgreSQL first:"
    echo "  Ubuntu/Debian: sudo apt-get install postgresql postgresql-contrib"
    echo "  Fedora/RHEL: sudo dnf install postgresql-server postgresql-contrib"
    exit 1
fi

echo -e "${GREEN}✓${NC} PostgreSQL is installed"

# Check if PostgreSQL is running
if ! sudo systemctl is-active --quiet postgresql; then
    echo -e "${YELLOW}⚠${NC} PostgreSQL is not running. Starting..."
    sudo systemctl start postgresql
    sleep 2
fi

echo -e "${GREEN}✓${NC} PostgreSQL is running"
echo ""

# Create database and user
echo "Creating database and user..."
sudo -u postgres psql << EOF
-- Drop existing database if exists (optional - comment out if you want to keep data)
-- DROP DATABASE IF EXISTS hms_db;
-- DROP USER IF EXISTS hmsadmin;

-- Create database
CREATE DATABASE hms_db;

-- Create user
CREATE USER hmsadmin WITH PASSWORD 'hms123';

-- Grant privileges
GRANT ALL PRIVILEGES ON DATABASE hms_db TO hmsadmin;

-- Connect to hms_db and grant schema privileges
\c hms_db

-- Create schema
CREATE SCHEMA IF NOT EXISTS hms;

-- Grant privileges on schema
GRANT ALL ON SCHEMA hms TO hmsadmin;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA hms TO hmsadmin;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA hms TO hmsadmin;

-- Set default privileges
ALTER DEFAULT PRIVILEGES IN SCHEMA hms GRANT ALL ON TABLES TO hmsadmin;
ALTER DEFAULT PRIVILEGES IN SCHEMA hms GRANT ALL ON SEQUENCES TO hmsadmin;

-- Set search path
ALTER DATABASE hms_db SET search_path TO hms, public;

\q
EOF

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓${NC} Database and user created successfully"
else
    echo -e "${RED}❌ Failed to create database${NC}"
    exit 1
fi

echo ""
echo "=========================================="
echo "Database Setup Complete!"
echo "=========================================="
echo ""
echo "Database Details:"
echo "  Host: localhost"
echo "  Port: 5432"
echo "  Database: hms_db"
echo "  Schema: hms"
echo "  User: hmsadmin"
echo "  Password: hms123"
echo ""
echo "Next Steps:"
echo "  1. Run the Spring Boot application: ./mvnw spring-boot:run"
echo "  2. Hibernate will auto-create all tables"
echo "  3. Configure IntelliJ database connection (see INTELLIJ_DATABASE_SETUP.md)"
echo ""
echo "Connection URL:"
echo "  jdbc:postgresql://localhost:5432/hms_db?currentSchema=hms"
echo ""
