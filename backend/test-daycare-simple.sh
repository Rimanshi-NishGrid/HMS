#!/bin/bash

BASE_URL="http://localhost:8080"

echo "========================================"
echo "DAYCARE MODULE SIMPLE TESTING"
echo "========================================"

# Test 1: Get active admissions (should be empty initially)
echo "1. Testing GET /api/daycare/active"
response=$(curl -s -X GET "$BASE_URL/api/daycare/active")
echo "Response: $response"
if echo "$response" | grep -q '"success":true'; then
    echo "✅ GET active admissions successful"
else
    echo "❌ GET active admissions failed"
fi

# Test 2: Test admission endpoint (will likely fail without auth but shows endpoint exists)
echo -e "\n2. Testing POST /api/daycare/admit (expected to fail without auth)"
ADMIT_DATA='{
    "patientId": 1,
    "doctorId": 1,
    "procedureType": "General Checkup",
    "chiefComplaint": "Patient has fever and headache",
    "totalCharges": 500.00,
    "notes": "Routine daycare admission"
}'

response=$(curl -s -X POST "$BASE_URL/api/daycare/admit?userId=1" \
    -H "Content-Type: application/json" \
    -d "$ADMIT_DATA")
echo "Response: $response"

# Test 3: Get daycare by ID (should fail with 404 but shows endpoint works)
echo -e "\n3. Testing GET /api/daycare/999"
response=$(curl -s -X GET "$BASE_URL/api/daycare/999")
echo "Response: $response"
if echo "$response" | grep -q '"success":false'; then
    echo "✅ GET daycare by ID endpoint working (404 as expected)"
else
    echo "❌ GET daycare by ID failed"
fi

# Test 4: Get admissions by patient
echo -e "\n4. Testing GET /api/daycare/patient/1"
response=$(curl -s -X GET "$BASE_URL/api/daycare/patient/1")
echo "Response: $response"
if echo "$response" | grep -q '"success":true'; then
    echo "✅ GET admissions by patient successful"
else
    echo "❌ GET admissions by patient failed"
fi

# Test 5: Get admissions by date range
echo -e "\n5. Testing GET /api/daycare/date-range"
TODAY=$(date -I)
response=$(curl -s -X GET "$BASE_URL/api/daycare/date-range?startDate=$TODAY&endDate=$TODAY")
echo "Response: $response"
if echo "$response" | grep -q '"success":true'; then
    echo "✅ GET admissions by date range successful"
else
    echo "❌ GET admissions by date range failed"
fi

echo -e "\n========================================"
echo "DAYCARE MODULE SIMPLE TESTING COMPLETED"
echo "========================================"
