#!/bin/bash

# Test script for the new doctor patients endpoint
# Run this after backend is started

BASE_URL="http://localhost:8080"

echo "========================================="
echo "Testing Doctor Patients Endpoint"
echo "========================================="
echo ""

# Step 1: Login as admin
echo "1. Logging in as admin..."
login_response=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin1234"}')

TOKEN=$(echo $login_response | jq -r '.data.token')

if [ "$TOKEN" != "null" ] && [ ! -z "$TOKEN" ]; then
    echo "✓ Login successful"
    echo "Token: ${TOKEN:0:50}..."
else
    echo "✗ Login failed"
    echo $login_response | jq '.'
    exit 1
fi
echo ""

# Step 2: Get all doctors to find a doctor ID
echo "2. Getting doctors list..."
doctors_response=$(curl -s -X GET "$BASE_URL/api/doctors?hospitalId=1" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json")

DOCTOR_ID=$(echo $doctors_response | jq -r '.data[0].id // empty')

if [ ! -z "$DOCTOR_ID" ]; then
    echo "✓ Found doctor ID: $DOCTOR_ID"
else
    echo "✗ No doctors found"
    exit 1
fi
echo ""

# Step 3: Test the new endpoint - Get patients by doctor
echo "3. Testing GET /api/appointments/doctor/$DOCTOR_ID/patients"
patients_response=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/api/appointments/doctor/$DOCTOR_ID/patients" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json")

http_code=$(echo "$patients_response" | tail -n1)
body=$(echo "$patients_response" | sed '$d')

echo "HTTP Status: $http_code"
echo ""

if [ "$http_code" -eq 200 ]; then
    echo "✓ Endpoint is working!"
    echo ""
    echo "Response:"
    echo "$body" | jq '.'
    echo ""
    
    # Count patients
    patient_count=$(echo "$body" | jq '.data | length')
    echo "Total patients for this doctor: $patient_count"
else
    echo "✗ Endpoint failed!"
    echo "$body" | jq '.'
    exit 1
fi
echo ""

# Step 4: Test existing endpoint for comparison
echo "4. Testing existing endpoint GET /api/appointments/doctor/$DOCTOR_ID?date=2026-02-27"
appointments_response=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/api/appointments/doctor/$DOCTOR_ID?date=2026-02-27" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json")

http_code=$(echo "$appointments_response" | tail -n1)
body=$(echo "$appointments_response" | sed '$d')

echo "HTTP Status: $http_code"
echo ""

if [ "$http_code" -eq 200 ]; then
    echo "✓ Existing endpoint is working!"
    appointment_count=$(echo "$body" | jq '.data | length')
    echo "Appointments for today: $appointment_count"
else
    echo "✗ Existing endpoint failed!"
fi
echo ""

echo "========================================="
echo "Test Complete!"
echo "========================================="
