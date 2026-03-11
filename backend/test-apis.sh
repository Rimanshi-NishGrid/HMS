#!/bin/bash

# HMS API Testing Script
# This script tests all major API endpoints

BASE_URL="http://localhost:8080"
TOKEN=""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "========================================="
echo "HMS API Testing Script"
echo "========================================="
echo ""

# Function to test endpoint
test_endpoint() {
    local method=$1
    local endpoint=$2
    local data=$3
    local description=$4
    
    echo -n "Testing: $description... "
    
    if [ "$method" == "GET" ]; then
        response=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL$endpoint" \
            -H "Authorization: Bearer $TOKEN")
    elif [ "$method" == "POST" ]; then
        response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL$endpoint" \
            -H "Content-Type: application/json" \
            -H "Authorization: Bearer $TOKEN" \
            -d "$data")
    fi
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    
    if [ "$http_code" -ge 200 ] && [ "$http_code" -lt 300 ]; then
        echo -e "${GREEN}✓ PASS${NC} (HTTP $http_code)"
    else
        echo -e "${RED}✗ FAIL${NC} (HTTP $http_code)"
        echo "Response: $body"
    fi
}

# Step 1: Login
echo "Step 1: Authentication"
echo "----------------------"
login_response=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin1234"}')

TOKEN=$(echo $login_response | jq -r '.data.token // empty')

if [ -z "$TOKEN" ]; then
    echo -e "${RED}✗ Login failed!${NC}"
    echo "Response: $login_response"
    exit 1
else
    echo -e "${GREEN}✓ Login successful${NC}"
    echo "Token: ${TOKEN:0:20}..."
fi

echo ""
echo "Step 2: Testing Endpoints"
echo "-------------------------"

# Test Patients
test_endpoint "GET" "/api/patients?hospitalId=1" "" "Get all patients"
test_endpoint "GET" "/api/patients/count?hospitalId=1" "" "Get patient count"

# Test Users
test_endpoint "GET" "/api/users?hospitalId=1" "" "Get all users"
test_endpoint "GET" "/api/users/role/DOCTOR?hospitalId=1" "" "Get doctors"

# Test Doctors
test_endpoint "GET" "/api/doctors?hospitalId=1" "" "Get all doctors"

# Test Departments
test_endpoint "GET" "/api/departments" "" "Get all departments"
test_endpoint "GET" "/api/departments/active" "" "Get active departments"

# Test Medicines
test_endpoint "GET" "/api/medicines" "" "Get all medicines"
test_endpoint "GET" "/api/medicines/search?query=Para" "" "Search medicines"

# Test Lab Tests
test_endpoint "GET" "/api/lab/tests" "" "Get all lab tests"

# Test Appointments (if any exist)
test_endpoint "GET" "/api/appointments/patient/1" "" "Get patient appointments"

# Test OPD Visits (if any exist)
test_endpoint "GET" "/api/opd/visits/patient/1" "" "Get patient OPD visits"

# Test Prescriptions (if any exist)
test_endpoint "GET" "/api/prescriptions/patient/1" "" "Get patient prescriptions"

# Test Lab Orders (if any exist)
test_endpoint "GET" "/api/lab/orders/patient/1?userId=1" "" "Get patient lab orders"

# Test Bills (if any exist)
test_endpoint "GET" "/api/bills/patient/1?userId=1" "" "Get patient bills