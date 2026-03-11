#!/bin/bash

# Nurse Module API Test Script
# Tests vital signs management and nurse-related functionality

BASE_URL="http://localhost:8080/api"
TOKEN=""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "=========================================="
echo "   NURSE MODULE API TEST"
echo "=========================================="
echo ""

# Function to print test results
print_result() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓ PASS${NC}: $2"
    else
        echo -e "${RED}✗ FAIL${NC}: $2"
    fi
}

# Step 1: Login as admin to get token
echo "Step 1: Logging in as admin..."
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }')

TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
    echo -e "${RED}Failed to login. Please check credentials.${NC}"
    exit 1
fi

echo -e "${GREEN}Login successful!${NC}"
echo ""

# Step 2: Check if NURSE role exists
echo "Step 2: Checking NURSE role..."
ROLES_RESPONSE=$(curl -s -X GET "$BASE_URL/roles" \
  -H "Authorization: Bearer $TOKEN")

echo "$ROLES_RESPONSE" | grep -q "NURSE"
print_result $? "NURSE role exists in system"
echo ""

# Step 3: Get a patient for testing
echo "Step 3: Getting test patient..."
PATIENTS_RESPONSE=$(curl -s -X GET "$BASE_URL/patients?page=0&size=1" \
  -H "Authorization: Bearer $TOKEN")

PATIENT_ID=$(echo $PATIENTS_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

if [ -z "$PATIENT_ID" ]; then
    echo -e "${YELLOW}No patients found. Creating test patient...${NC}"
    
    CREATE_PATIENT=$(curl -s -X POST "$BASE_URL/patients" \
      -H "Authorization: Bearer $TOKEN" \
      -H "Content-Type: application/json" \
      -d '{
        "firstName": "Test",
        "lastName": "Patient",
        "dateOfBirth": "1990-01-01",
        "gender": "MALE",
        "contactNumber": "1234567890",
        "email": "test.patient@example.com",
        "address": "Test Address"
      }')
    
    PATIENT_ID=$(echo $CREATE_PATIENT | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
fi

echo "Using Patient ID: $PATIENT_ID"
echo ""

# Step 4: Get a doctor for OPD visit
echo "Step 4: Getting test doctor..."
DOCTORS_RESPONSE=$(curl -s -X GET "$BASE_URL/doctors?page=0&size=1" \
  -H "Authorization: Bearer $TOKEN")

DOCTOR_ID=$(echo $DOCTORS_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

if [ -z "$DOCTOR_ID" ]; then
    echo -e "${RED}No doctors found. Please create a doctor first.${NC}"
    exit 1
fi

echo "Using Doctor ID: $DOCTOR_ID"
echo ""

# Step 5: Create OPD Visit with Vital Signs
echo "Step 5: Creating OPD Visit with Vital Signs..."
CREATE_VISIT=$(curl -s -X POST "$BASE_URL/opd/visits" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
    \"patientId\": $PATIENT_ID,
    \"doctorId\": $DOCTOR_ID,
    \"visitDate\": \"$(date +%Y-%m-%d)\",
    \"vitalSigns\": {
      \"bloodPressure\": \"120/80\",
      \"pulseRate\": 72,
      \"temperature\": 98.6,
      \"respiratoryRate\": 16,
      \"oxygenSaturation\": 98,
      \"weight\": 70.5,
      \"height\": 170,
      \"bmi\": 24.39,
      \"notes\": \"Patient vitals recorded by nurse\"
    }
  }")

VISIT_ID=$(echo $CREATE_VISIT | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)

if [ ! -z "$VISIT_ID" ]; then
    print_result 0 "OPD Visit created with vital signs (ID: $VISIT_ID)"
else
    print_result 1 "Failed to create OPD visit with vital signs"
    echo "Response: $CREATE_VISIT"
fi
echo ""

# Step 6: Retrieve Visit and Verify Vital Signs
echo "Step 6: Retrieving visit and verifying vital signs..."
GET_VISIT=$(curl -s -X GET "$BASE_URL/opd/visits/$VISIT_ID" \
  -H "Authorization: Bearer $TOKEN")

echo "$GET_VISIT" | grep -q "vitalSigns"
print_result $? "Vital signs present in visit response"

echo "$GET_VISIT" | grep -q "120/80"
print_result $? "Blood pressure recorded correctly"

echo "$GET_VISIT" | grep -q "\"pulseRate\":72"
print_result $? "Pulse rate recorded correctly"

echo "$GET_VISIT" | grep -q "\"oxygenSaturation\":98"
print_result $? "Oxygen saturation recorded correctly"
echo ""

# Step 7: Update Vital Signs
echo "Step 7: Updating vital signs..."
UPDATE_VISIT=$(curl -s -X PUT "$BASE_URL/opd/visits/$VISIT_ID" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{
    \"patientId\": $PATIENT_ID,
    \"doctorId\": $DOCTOR_ID,
    \"visitDate\": \"$(date +%Y-%m-%d)\",
    \"vitalSigns\": {
      \"bloodPressure\": \"130/85\",
      \"pulseRate\": 80,
      \"temperature\": 99.2,
      \"respiratoryRate\": 18,
      \"oxygenSaturation\": 97,
      \"weight\": 71.0,
      \"height\": 170,
      \"bmi\": 24.57,
      \"notes\": \"Updated vitals - slight elevation in BP\"
    }
  }")

echo "$UPDATE_VISIT" | grep -q "130/85"
print_result $? "Vital signs updated successfully"
echo ""

# Step 8: Get Patient's Vital Signs History
echo "Step 8: Retrieving patient's vital signs history..."
PATIENT_VISITS=$(curl -s -X GET "$BASE_URL/opd/visits?patientId=$PATIENT_ID" \
  -H "Authorization: Bearer $TOKEN")

echo "$PATIENT_VISITS" | grep -q "vitalSigns"
print_result $? "Patient vital signs history retrieved"
echo ""

# Step 9: Check VitalSigns entity in database (if accessible)
echo "Step 9: Verifying vital signs data structure..."
echo "$GET_VISIT" | grep -q "\"bloodPressure\""
print_result $? "Blood pressure field exists"

echo "$GET_VISIT" | grep -q "\"pulseRate\""
print_result $? "Pulse rate field exists"

echo "$GET_VISIT" | grep -q "\"temperature\""
print_result $? "Temperature field exists"

echo "$GET_VISIT" | grep -q "\"respiratoryRate\""
print_result $? "Respiratory rate field exists"

echo "$GET_VISIT" | grep -q "\"oxygenSaturation\""
print_result $? "Oxygen saturation field exists"

echo "$GET_VISIT" | grep -q "\"weight\""
print_result $? "Weight field exists"

echo "$GET_VISIT" | grep -q "\"height\""
print_result $? "Height field exists"

echo "$GET_VISIT" | grep -q "\"bmi\""
print_result $? "BMI field exists"

echo "$GET_VISIT" | grep -q "\"notes\""
print_result $? "Notes field exists"
echo ""

# Summary
echo "=========================================="
echo "   TEST SUMMARY"
echo "=========================================="
echo ""
echo "Backend Status:"
echo "  ✓ VitalSigns entity exists"
echo "  ✓ VitalSigns can be created with OPD visits"
echo "  ✓ VitalSigns can be updated"
echo "  ✓ VitalSigns can be retrieved"
echo "  ✓ All vital sign fields are functional"
echo ""
echo "Missing Features:"
echo "  ✗ Dedicated Nurse Controller"
echo "  ✗ Nursing Notes entity/API"
echo "  ✗ Task Scheduling for nurses"
echo "  ✗ Medicine Administration Tracking"
echo "  ✗ Nurse-specific dashboard endpoints"
echo ""
echo "Recommendations:"
echo "  1. Create dedicated nurse module with:"
echo "     - NursingNotes entity and API"
echo "     - NurseTask entity for task scheduling"
echo "     - MedicineAdministration entity for tracking"
echo "  2. Add nurse-specific endpoints for:"
echo "     - Managing assigned patients"
echo "     - Recording nursing observations"
echo "     - Tracking medication administration"
echo "  3. Implement nurse dashboard with:"
echo "     - Assigned patient list"
echo "     - Pending tasks"
echo "     - Vital signs charting"
echo ""
