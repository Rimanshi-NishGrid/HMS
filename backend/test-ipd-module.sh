#!/bin/bash

# IPD Module API Testing Script
# Tests all IPD endpoints: Wards, Beds, Admissions, Nursing Notes, and Billing

BASE_URL="http://localhost:8080/api"
TOKEN=""

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Test counters
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

# Function to print test results
print_result() {
    TOTAL_TESTS=$((TOTAL_TESTS + 1))
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓ PASS${NC}: $2"
        PASSED_TESTS=$((PASSED_TESTS + 1))
    else
        echo -e "${RED}✗ FAIL${NC}: $2"
        FAILED_TESTS=$((FAILED_TESTS + 1))
    fi
}

# Function to print section header
print_header() {
    echo ""
    echo -e "${YELLOW}========================================${NC}"
    echo -e "${YELLOW}$1${NC}"
    echo -e "${YELLOW}========================================${NC}"
}

# Login and get token
print_header "1. AUTHENTICATION"
echo "Logging in as admin..."
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin1234"
  }')

TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -n "$TOKEN" ]; then
    print_result 0 "Login successful"
    echo "Token: ${TOKEN:0:20}..."
else
    print_result 1 "Login failed"
    echo "Response: $LOGIN_RESPONSE"
    exit 1
fi

# Get user ID
USER_ID=$(echo $LOGIN_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
echo "User ID: $USER_ID"

# ========================================
# WARD MANAGEMENT TESTS
# ========================================
print_header "2. WARD MANAGEMENT"

# Test 2.1: Get All Wards (skip creation, use existing)
echo "Fetching all wards..."
GET_WARDS_RESPONSE=$(curl -s -X GET "$BASE_URL/ipd/wards" \
  -H "Authorization: Bearer $TOKEN")

WARD_ID=$(echo $GET_WARDS_RESPONSE | jq -r '.data[0].id' 2>/dev/null)

if [ -n "$WARD_ID" ]; then
    print_result 0 "Get all wards (Ward ID: $WARD_ID)"
else
    print_result 1 "Get all wards"
    echo "Response: $GET_WARDS_RESPONSE"
fi

# Test 2.2: Get Ward by ID
if [ -n "$WARD_ID" ]; then
    echo "Fetching ward by ID..."
    GET_WARD_RESPONSE=$(curl -s -X GET "$BASE_URL/ipd/wards/$WARD_ID" \
      -H "Authorization: Bearer $TOKEN")
    
    if echo "$GET_WARD_RESPONSE" | jq -e ".data.id == $WARD_ID" > /dev/null 2>&1; then
        print_result 0 "Get ward by ID"
    else
        print_result 1 "Get ward by ID"
    fi
fi

# Test 2.3: Get Beds by Ward
if [ -n "$WARD_ID" ]; then
    echo "Fetching beds for ward..."
    GET_BEDS_RESPONSE=$(curl -s -X GET "$BASE_URL/ipd/wards/$WARD_ID/beds" \
      -H "Authorization: Bearer $TOKEN")
    
    BED_ID=$(echo $GET_BEDS_RESPONSE | jq -r '.data[0].id' 2>/dev/null)
    
    if [ -n "$BED_ID" ]; then
        print_result 0 "Get beds by ward (Found Bed ID: $BED_ID)"
    else
        print_result 1 "Get beds by ward"
    fi
fi

# Test 2.4: Get Available Beds
if [ -n "$WARD_ID" ]; then
    echo "Fetching available beds..."
    GET_AVAILABLE_BEDS=$(curl -s -X GET "$BASE_URL/ipd/wards/$WARD_ID/beds/available" \
      -H "Authorization: Bearer $TOKEN")
    
    if echo "$GET_AVAILABLE_BEDS" | jq -e '.data[0].status == "AVAILABLE"' > /dev/null 2>&1; then
        print_result 0 "Get available beds"
    else
        print_result 1 "Get available beds"
    fi
fi

# ========================================
# ADMISSION TESTS
# ========================================
print_header "3. ADMISSION MANAGEMENT"

# Get a patient ID (assuming patients exist)
echo "Fetching patients..."
PATIENTS_RESPONSE=$(curl -s -X GET "$BASE_URL/patients?hospitalId=1" \
  -H "Authorization: Bearer $TOKEN")
PATIENT_ID=$(echo $PATIENTS_RESPONSE | jq -r '.data[0].id' 2>/dev/null)

# Get a doctor ID
echo "Fetching doctors..."
DOCTORS_RESPONSE=$(curl -s -X GET "$BASE_URL/doctors?hospitalId=1" \
  -H "Authorization: Bearer $TOKEN")
DOCTOR_ID=$(echo $DOCTORS_RESPONSE | jq -r '.data[0].id' 2>/dev/null)

echo "Patient ID: $PATIENT_ID, Doctor ID: $DOCTOR_ID, Bed ID: $BED_ID"

# Test 3.1: Admit Patient
if [ -n "$PATIENT_ID" ] && [ -n "$DOCTOR_ID" ] && [ -n "$BED_ID" ]; then
    echo "Admitting patient..."
    ADMIT_RESPONSE=$(curl -s -X POST "$BASE_URL/ipd/admissions?userId=$USER_ID" \
      -H "Authorization: Bearer $TOKEN" \
      -H "Content-Type: application/json" \
      -d "{
        \"patientId\": $PATIENT_ID,
        \"doctorId\": $DOCTOR_ID,
        \"bedId\": $BED_ID,
        \"admissionDate\": \"2024-03-07\",
        \"expectedDischargeDate\": \"2024-03-14\",
        \"admissionType\": \"PLANNED\",
        \"reasonForAdmission\": \"Routine surgery\",
        \"diagnosis\": \"Appendicitis\",
        \"notes\": \"Patient stable\"
      }")
    
    ADMISSION_ID=$(echo $ADMIT_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
    
    if [ -n "$ADMISSION_ID" ]; then
        print_result 0 "Admit patient (Admission ID: $ADMISSION_ID)"
    else
        print_result 1 "Admit patient"
        echo "Response: $ADMIT_RESPONSE"
    fi
else
    print_result 1 "Admit patient (Missing patient, doctor, or bed)"
fi

# Test 3.2: Get Active Admissions
echo "Fetching active admissions..."
GET_ADMISSIONS=$(curl -s -X GET "$BASE_URL/ipd/admissions" \
  -H "Authorization: Bearer $TOKEN")

if echo "$GET_ADMISSIONS" | grep -q "\"status\":\"ADMITTED\""; then
    print_result 0 "Get active admissions"
else
    print_result 1 "Get active admissions"
fi

# Test 3.3: Get Admission by ID
if [ -n "$ADMISSION_ID" ]; then
    echo "Fetching admission by ID..."
    GET_ADMISSION=$(curl -s -X GET "$BASE_URL/ipd/admissions/$ADMISSION_ID" \
      -H "Authorization: Bearer $TOKEN")
    
    if echo "$GET_ADMISSION" | grep -q "\"id\":$ADMISSION_ID"; then
        print_result 0 "Get admission by ID"
    else
        print_result 1 "Get admission by ID"
    fi
fi

# Test 3.4: Get Admissions by Patient
if [ -n "$PATIENT_ID" ]; then
    echo "Fetching admissions by patient..."
    GET_PATIENT_ADMISSIONS=$(curl -s -X GET "$BASE_URL/ipd/admissions/patient/$PATIENT_ID" \
      -H "Authorization: Bearer $TOKEN")
    
    if echo "$GET_PATIENT_ADMISSIONS" | grep -q "\"success\":true"; then
        print_result 0 "Get admissions by patient"
    else
        print_result 1 "Get admissions by patient"
    fi
fi

# ========================================
# NURSING NOTES TESTS
# ========================================
print_header "4. NURSING NOTES"

# Test 4.1: Add Nursing Note
if [ -n "$ADMISSION_ID" ]; then
    echo "Adding nursing note..."
    ADD_NOTE_RESPONSE=$(curl -s -X POST "$BASE_URL/ipd/nursing/notes?userId=$USER_ID" \
      -H "Authorization: Bearer $TOKEN" \
      -H "Content-Type: application/json" \
      -d "{
        \"admissionId\": $ADMISSION_ID,
        \"vitalSigns\": \"{\\\"bp\\\":\\\"120/80\\\",\\\"pulse\\\":\\\"72\\\",\\\"temp\\\":\\\"98.6\\\"}\",
        \"observations\": \"Patient is stable and comfortable\",
        \"careProvided\": \"Wound dressing changed\",
        \"medicationsAdministered\": \"Paracetamol 500mg\",
        \"intakeOutput\": \"Intake: 1500ml, Output: 1200ml\",
        \"notes\": \"Continue monitoring\"
      }")
    
    NOTE_ID=$(echo $ADD_NOTE_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
    
    if [ -n "$NOTE_ID" ]; then
        print_result 0 "Add nursing note (Note ID: $NOTE_ID)"
    else
        print_result 1 "Add nursing note"
        echo "Response: $ADD_NOTE_RESPONSE"
    fi
fi

# Test 4.2: Get Notes by Admission
if [ -n "$ADMISSION_ID" ]; then
    echo "Fetching nursing notes by admission..."
    GET_NOTES=$(curl -s -X GET "$BASE_URL/ipd/nursing/notes/admission/$ADMISSION_ID" \
      -H "Authorization: Bearer $TOKEN")
    
    if echo "$GET_NOTES" | grep -q "\"success\":true"; then
        print_result 0 "Get nursing notes by admission"
    else
        print_result 1 "Get nursing notes by admission"
    fi
fi

# Test 4.3: Get Note by ID
if [ -n "$NOTE_ID" ]; then
    echo "Fetching nursing note by ID..."
    GET_NOTE=$(curl -s -X GET "$BASE_URL/ipd/nursing/notes/$NOTE_ID" \
      -H "Authorization: Bearer $TOKEN")
    
    if echo "$GET_NOTE" | grep -q "\"id\":$NOTE_ID"; then
        print_result 0 "Get nursing note by ID"
    else
        print_result 1 "Get nursing note by ID"
    fi
fi

# ========================================
# BILLING TESTS
# ========================================
print_header "5. IPD BILLING"

# Test 5.1: Generate Bill
if [ -n "$ADMISSION_ID" ]; then
    echo "Generating IPD bill..."
    GENERATE_BILL=$(curl -s -X POST "$BASE_URL/ipd/billing/generate?admissionId=$ADMISSION_ID&userId=$USER_ID&fromDate=2024-03-07&toDate=2024-03-10" \
      -H "Authorization: Bearer $TOKEN")
    
    BILL_ID=$(echo $GENERATE_BILL | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
    
    if [ -n "$BILL_ID" ]; then
        print_result 0 "Generate IPD bill (Bill ID: $BILL_ID)"
    else
        print_result 1 "Generate IPD bill"
        echo "Response: $GENERATE_BILL"
    fi
fi

# Test 5.2: Get Bills by Admission
if [ -n "$ADMISSION_ID" ]; then
    echo "Fetching bills by admission..."
    GET_BILLS=$(curl -s -X GET "$BASE_URL/ipd/billing/admission/$ADMISSION_ID" \
      -H "Authorization: Bearer $TOKEN")
    
    if echo "$GET_BILLS" | grep -q "\"success\":true"; then
        print_result 0 "Get bills by admission"
    else
        print_result 1 "Get bills by admission"
    fi
fi

# ========================================
# BED TRANSFER TEST
# ========================================
print_header "6. BED TRANSFER"

# Get another available bed for transfer
if [ -n "$WARD_ID" ] && [ -n "$ADMISSION_ID" ]; then
    echo "Getting another available bed..."
    AVAILABLE_BEDS=$(curl -s -X GET "$BASE_URL/ipd/wards/$WARD_ID/beds/available" \
      -H "Authorization: Bearer $TOKEN")
    
    NEW_BED_ID=$(echo $AVAILABLE_BEDS | grep -o '"id":[0-9]*' | head -2 | tail -1 | cut -d':' -f2)
    
    if [ -n "$NEW_BED_ID" ] && [ "$NEW_BED_ID" != "$BED_ID" ]; then
        echo "Transferring patient to new bed..."
        TRANSFER_RESPONSE=$(curl -s -X PATCH "$BASE_URL/ipd/admissions/$ADMISSION_ID/transfer" \
          -H "Authorization: Bearer $TOKEN" \
          -H "Content-Type: application/json" \
          -d "{
            \"newBedId\": $NEW_BED_ID,
            \"reason\": \"Better room availability\"
          }")
        
        if echo "$TRANSFER_RESPONSE" | grep -q "\"success\":true"; then
            print_result 0 "Transfer bed"
        else
            print_result 1 "Transfer bed"
            echo "Response: $TRANSFER_RESPONSE"
        fi
    else
        print_result 1 "Transfer bed (No available bed for transfer)"
    fi
fi

# ========================================
# DISCHARGE TEST
# ========================================
print_header "7. PATIENT DISCHARGE"

# Test 7.1: Discharge Patient
if [ -n "$ADMISSION_ID" ]; then
    echo "Discharging patient..."
    DISCHARGE_RESPONSE=$(curl -s -X PATCH "$BASE_URL/ipd/admissions/$ADMISSION_ID/discharge?userId=$USER_ID" \
      -H "Authorization: Bearer $TOKEN" \
      -H "Content-Type: application/json" \
      -d '{
        "dischargeDate": "2024-03-10",
        "dischargeSummary": "Patient recovered well from surgery",
        "dischargeInstructions": "Take medications as prescribed, follow-up in 1 week"
      }')
    
    if echo "$DISCHARGE_RESPONSE" | grep -q "\"status\":\"DISCHARGED\""; then
        print_result 0 "Discharge patient"
    else
        print_result 1 "Discharge patient"
        echo "Response: $DISCHARGE_RESPONSE"
    fi
fi

# ========================================
# SUMMARY
# ========================================
print_header "TEST SUMMARY"
echo "Total Tests: $TOTAL_TESTS"
echo -e "${GREEN}Passed: $PASSED_TESTS${NC}"
echo -e "${RED}Failed: $FAILED_TESTS${NC}"

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "\n${GREEN}✓ ALL TESTS PASSED!${NC}"
    exit 0
else
    echo -e "\n${RED}✗ SOME TESTS FAILED${NC}"
    exit 1
fi
