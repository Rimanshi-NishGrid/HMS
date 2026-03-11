#!/bin/bash

# Pharmacy Module API Testing Script

BASE_URL="http://localhost:8080"
HOSPITAL_ID=1

# Colors
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

# Counters
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

test_api() {
    local test_name=$1
    local method=$2
    local endpoint=$3
    local data=$4
    local expected_status=${5:-200}
    
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    
    echo -e "${BLUE}Testing: ${test_name}${NC}"
    
    if [ -z "$data" ]; then
        response=$(curl -s -w "\n%{http_code}" -X $method "$BASE_URL$endpoint" \
            -H "Authorization: Bearer $TOKEN" \
            -H "Content-Type: application/json")
    else
        response=$(curl -s -w "\n%{http_code}" -X $method "$BASE_URL$endpoint" \
            -H "Authorization: Bearer $TOKEN" \
            -H "Content-Type: application/json" \
            -d "$data")
    fi
    
    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')
    
    if [ "$http_code" -eq "$expected_status" ] || [ "$http_code" -eq 200 ] || [ "$http_code" -eq 201 ]; then
        echo -e "${GREEN}✓ PASSED${NC} (HTTP $http_code)"
        PASSED_TESTS=$((PASSED_TESTS + 1))
        echo "$body" | jq -r '.message // "Success"' 2>/dev/null || echo "Success"
    else
        echo -e "${RED}✗ FAILED${NC} (HTTP $http_code)"
        FAILED_TESTS=$((FAILED_TESTS + 1))
        echo "$body" | jq '.' 2>/dev/null || echo "$body"
    fi
    echo ""
    
    echo "$body"
}

echo -e "${YELLOW}========================================${NC}"
echo -e "${YELLOW}Pharmacy Module API Test${NC}"
echo -e "${YELLOW}========================================${NC}"
echo ""

# Authentication
echo -e "${BLUE}=== 1. AUTHENTICATION ===${NC}"
echo ""

echo "Logging in as admin..."
login_response=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin1234"}')

TOKEN=$(echo $login_response | jq -r '.data.token')

if [ "$TOKEN" != "null" ] && [ ! -z "$TOKEN" ]; then
    echo -e "${GREEN}✓ Login successful${NC}"
    PASSED_TESTS=$((PASSED_TESTS + 1))
else
    echo -e "${RED}✗ Login failed${NC}"
    FAILED_TESTS=$((FAILED_TESTS + 1))
    exit 1
fi
TOTAL_TESTS=$((TOTAL_TESTS + 1))
echo ""

# Medicine Master
echo -e "${BLUE}=== 2. MEDICINE MASTER ===${NC}"
echo ""

test_api "Get All Medicines" "GET" "/api/medicines"
test_api "Search Medicines" "GET" "/api/medicines/search?query=Para"
test_api "Get Low Stock Medicines" "GET" "/api/medicines/low-stock"

# Stock Management
echo -e "${BLUE}=== 3. STOCK MANAGEMENT ===${NC}"
echo ""

test_api "Get Batches by Medicine" "GET" "/api/pharmacy/stock/batches/medicine/1"
test_api "Get Low Stock Alerts" "GET" "/api/pharmacy/stock/alerts/low-stock"
test_api "Get Expiry Alerts" "GET" "/api/pharmacy/stock/alerts/expiry?daysAhead=90"
test_api "Get All Alerts" "GET" "/api/pharmacy/stock/alerts/all"
test_api "Get Expiring Batches" "GET" "/api/pharmacy/stock/batches/expiring?daysAhead=90"

# Vendors
echo -e "${BLUE}=== 4. VENDORS ===${NC}"
echo ""

test_api "Get All Vendors" "GET" "/api/pharmacy/vendors"
test_api "Get Active Vendors" "GET" "/api/pharmacy/vendors/active"

# Dispensing
echo -e "${BLUE}=== 5. DISPENSING ===${NC}"
echo ""

test_api "Get Dispensing Records" "GET" "/api/pharmacy/dispensing/date-range?startDate=2026-01-01&endDate=2026-12-31"
test_api "Get Daily Revenue" "GET" "/api/pharmacy/dispensing/revenue/daily?date=2026-03-02"

# Summary
echo ""
echo -e "${YELLOW}========================================${NC}"
echo -e "${YELLOW}PHARMACY MODULE TEST SUMMARY${NC}"
echo -e "${YELLOW}========================================${NC}"
echo -e "Total Tests: ${TOTAL_TESTS}"
echo -e "${GREEN}Passed: ${PASSED_TESTS}${NC}"
echo -e "${RED}Failed: ${FAILED_TESTS}${NC}"
echo ""

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "${GREEN}✓ ALL PHARMACY MODULE TESTS PASSED!${NC}"
    exit 0
else
    echo -e "${RED}✗ SOME TESTS FAILED${NC}"
    exit 1
fi
