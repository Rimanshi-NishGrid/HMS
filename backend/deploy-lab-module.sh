#!/bin/bash

# Lab Module Deployment Script
# This script will deploy the new lab module features

set -e  # Exit on error

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Lab Module Deployment Script${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""

# Step 1: Database Migration
echo -e "${YELLOW}Step 1: Running Database Migration...${NC}"
PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db << 'EOF'
-- Add critical value fields to lab_result_parameters
ALTER TABLE lab_result_parameters 
ADD COLUMN IF NOT EXISTS is_critical BOOLEAN DEFAULT FALSE,
ADD COLUMN IF NOT EXISTS critical_low VARCHAR(50),
ADD COLUMN IF NOT EXISTS critical_high VARCHAR(50);

-- Create critical ranges table for test templates
CREATE TABLE IF NOT EXISTS lab_test_critical_ranges (
    test_template_id BIGINT NOT NULL,
    parameter_name VARCHAR(255) NOT NULL,
    critical_range VARCHAR(255),
    PRIMARY KEY (test_template_id, parameter_name),
    FOREIGN KEY (test_template_id) REFERENCES lab_test_templates(id) ON DELETE CASCADE
);
EOF

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Database migration completed successfully${NC}"
else
    echo -e "${RED}✗ Database migration failed${NC}"
    exit 1
fi
echo ""

# Step 2: Check if backend is running
echo -e "${YELLOW}Step 2: Checking Backend Status...${NC}"
BACKEND_PID=$(ps aux | grep "HospitalManagementSystemApplication" | grep -v grep | awk '{print $2}')

if [ ! -z "$BACKEND_PID" ]; then
    echo -e "${YELLOW}Backend is currently running (PID: $BACKEND_PID)${NC}"
    echo -e "${YELLOW}Please stop the backend manually and rebuild it with the new changes.${NC}"
    echo ""
    echo -e "${BLUE}To stop the backend:${NC}"
    echo -e "  kill $BACKEND_PID"
    echo ""
    echo -e "${BLUE}To rebuild and restart:${NC}"
    echo -e "  1. In IntelliJ IDEA: Click 'Build' > 'Rebuild Project'"
    echo -e "  2. Then click the 'Run' button"
    echo ""
    echo -e "${BLUE}Or using Maven:${NC}"
    echo -e "  mvn clean install -DskipTests"
    echo -e "  mvn spring-boot:run"
else
    echo -e "${GREEN}✓ No backend process found${NC}"
    echo -e "${BLUE}You can now start the backend with the new changes${NC}"
fi
echo ""

# Step 3: Instructions
echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Next Steps:${NC}"
echo -e "${BLUE}========================================${NC}"
echo ""
echo -e "1. ${YELLOW}Rebuild the backend${NC} to include new changes:"
echo -e "   - iText7 PDF library"
echo -e "   - LabPdfService for PDF generation"
echo -e "   - CriticalValueAlertService for alerts"
echo -e "   - New API endpoints for PDF and portals"
echo ""
echo -e "2. ${YELLOW}Start the backend${NC}"
echo ""
echo -e "3. ${YELLOW}Run the test script${NC}:"
echo -e "   cd backend"
echo -e "   ./test-lab-module.sh"
echo ""
echo -e "${GREEN}Database migration completed successfully!${NC}"
echo -e "${YELLOW}Backend rebuild and restart required to use new features.${NC}"
