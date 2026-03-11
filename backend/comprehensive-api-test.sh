#!/bin/bash

# Comprehensive API Testing Script for HMS Backend
# Tests all major endpoints across all modules

BASE_URL="http://localhost:8080"
HOSPITAL_ID=1

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Counters
TOTAL_TESTS=0
PASSED_TESTS=0
FAILED_TESTS=0

echo -e "${YELLOW}========================================${NC}"
echo -e "${YELLOW}Cleaning up test data from previous runs...${NC}"
echo -e "${YELLOW}========================================${NC}"
PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -f cleanup-test-data.sql > /dev/null 2>&1
if [ $? -eq 0 ]; then
    echo -e "${GREEN}✓ Test data cleaned up successfully${NC}"
else
    echo -e "${YELLOW}⚠ Could not clean up test data (may not exist)${NC}"
fi
echo ""

# Test result function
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
        echo "$body" | jq -r '.message // .data // "Success"' 2>/dev/null || echo "Success"
    else
        echo -e "${RED}✗ FAILED${NC} (HTTP $http_code)"
        FAILED_TESTS=$((FAILED_TESTS + 1))
        echo "$body" | jq '.' 2>/dev/null || echo "$body"
    fi
    echo ""
}

echo -e "${YELLOW}========================================${NC}"
echo -e "${YELLOW}HMS Backend Comprehensive API Test${NC}"
echo -e "${YELLOW}========================================${NC}"
echo ""

# Step 1: Authentication
echo -e "${BLUE}=== 1. AUTHENTICATION MODULE ===${NC}"
echo ""

echo "Logging in as admin..."
login_response=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin1234"}')

TOKEN=$(echo $login_response | jq -r '.data.token')

if [ "$TOKEN" != "null" ] && [ ! -z "$TOKEN" ]; then
    echo -e "${GREEN}✓ Login successful${NC}"
    echo "Token: ${TOKEN:0:50}..."
    PASSED_TESTS=$((PASSED_TESTS + 1))
else
    echo -e "${RED}✗ Login failed${NC}"
    echo $login_response | jq '.'
    FAILED_TESTS=$((FAILED_TESTS + 1))
    exit 1
fi
TOTAL_TESTS=$((TOTAL_TESTS + 1))
echo ""

test_api "Auth Test Endpoint" "GET" "/api/auth/test" "" 200

# Step 2: Departments
echo -e "${BLUE}=== 2. DEPARTMENTS MODULE ===${NC}"
echo ""
test_api "Get All Departments" "GET" "/api/departments"
test_api "Get Active Departments" "GET" "/api/departments/active"
test_api "Get Department by ID" "GET" "/api/departments/1"

# Step 3: Roles
echo -e "${BLUE}=== 3. ROLES MODULE ===${NC}"
echo ""
test_api "Get All Roles" "GET" "/api/roles"

# Step 4: Hospitals
echo -e "${BLUE}=== 4. HOSPITALS MODULE ===${NC}"
echo ""
test_api "Get All Hospitals" "GET" "/api/hospitals"
test_api "Get Hospital by ID" "GET" "/api/hospitals/1"

# Step 5: Users
echo -e "${BLUE}=== 5. USERS MODULE ===${NC}"
echo ""
test_api "Get All Users" "GET" "/api/users?hospitalId=$HOSPITAL_ID"
test_api "Get Users by Role (ADMIN)" "GET" "/api/users/role/ADMIN?hospitalId=$HOSPITAL_ID"

# Step 5b: Admin / Super Admins
echo -e "${BLUE}=== 5b. ADMIN / SUPER ADMINS ===${NC}"
echo ""
test_api "Get All Super Admins" "GET" "/api/admin/superadmins?hospitalId=$HOSPITAL_ID"
test_api "Get All Permissions" "GET" "/api/admin/permissions"

# Create a test user with unique username
TIMESTAMP=$(date +%s)
USER_DATA="{
  \"username\": \"test.doctor.${TIMESTAMP}\",
  \"email\": \"test.doctor.${TIMESTAMP}@hospital.com\",
  \"password\": \"test123\",
  \"firstName\": \"Test\",
  \"lastName\": \"Doctor\",
  \"mobile\": \"99999${TIMESTAMP: -5}\",
  \"status\": \"ACTIVE\",
  \"roleNames\": [\"DOCTOR\"]
}"
test_api "Create User" "POST" "/api/users?hospitalId=$HOSPITAL_ID" "$USER_DATA" 201

# Step 6: Patients
echo -e "${BLUE}=== 6. PATIENTS MODULE ===${NC}"
echo ""
test_api "Get All Patients" "GET" "/api/patients?hospitalId=$HOSPITAL_ID"
test_api "Get Patient Count" "GET" "/api/patients/count?hospitalId=$HOSPITAL_ID"

# Create a test patient with unique phone
TIMESTAMP=$(date +%s)
PATIENT_DATA="{
  \"firstName\": \"Test\",
  \"lastName\": \"Patient\",
  \"dateOfBirth\": \"1990-01-01\",
  \"gender\": \"MALE\",
  \"bloodGroup\": \"O+\",
  \"phone\": \"98765${TIMESTAMP: -5}\",
  \"email\": \"test.patient.${TIMESTAMP}@example.com\",
  \"address\": \"123 Test St\",
  \"city\": \"Mumbai\",
  \"state\": \"Maharashtra\",
  \"pincode\": \"400001\",
  \"emergencyContactName\": \"Emergency Contact\",
  \"emergencyContactPhone\": \"9876543299\",
  \"password\": \"patient123\"
}"
test_api "Register Patient" "POST" "/api/patients?hospitalId=$HOSPITAL_ID" "$PATIENT_DATA" 201

# Step 7: Doctors
echo -e "${BLUE}=== 7. DOCTORS MODULE ===${NC}"
echo ""
test_api "Get All Doctors" "GET" "/api/doctors?hospitalId=$HOSPITAL_ID"

# Step 8: Appointments
echo -e "${BLUE}=== 8. APPOINTMENTS MODULE ===${NC}"
echo ""
test_api "Get All Appointments" "GET" "/api/appointments?hospitalId=$HOSPITAL_ID"
test_api "Get Appointments by Doctor (with date)" "GET" "/api/appointments/doctor/1?date=2026-02-27"
test_api "Get Patients by Doctor" "GET" "/api/appointments/doctor/1/patients"
test_api "Get Appointment Stats" "GET" "/api/appointments/stats?hospitalId=$HOSPITAL_ID"

# Step 9: Medicines
echo -e "${BLUE}=== 9. MEDICINES MODULE ===${NC}"
echo ""
test_api "Get All Medicines" "GET" "/api/medicines"
test_api "Search Medicines" "GET" "/api/medicines/search?query=Para"
test_api "Get Low Stock Medicines" "GET" "/api/medicines/low-stock"

# Step 10: Lab Test Templates
echo -e "${BLUE}=== 10. LAB TEST TEMPLATES MODULE ===${NC}"
echo ""
test_api "Get All Lab Tests" "GET" "/api/lab/test-templates"
test_api "Get Lab Tests by Category" "GET" "/api/lab/test-templates/category/HEMATOLOGY"
test_api "Search Lab Tests" "GET" "/api/lab/test-templates/search?query=blood"

# Step 11: Lab Orders
echo -e "${BLUE}=== 11. LAB ORDERS MODULE ===${NC}"
echo ""
test_api "Get Lab Orders by Status" "GET" "/api/lab/orders/status/PENDING?userId=1"

# Step 12: OPD Visits
echo -e "${BLUE}=== 12. OPD VISITS MODULE ===${NC}"
echo ""
test_api "Get All OPD Visits" "GET" "/api/opd/visits?hospitalId=$HOSPITAL_ID"

# Step 13: Prescriptions
echo -e "${BLUE}=== 13. PRESCRIPTIONS MODULE ===${NC}"
echo ""
test_api "Get All Prescriptions" "GET" "/api/prescriptions?hospitalId=$HOSPITAL_ID"

# Step 14: Pharmacy Inventory
echo -e "${BLUE}=== 14. PHARMACY INVENTORY MODULE ===${NC}"
echo ""
test_api "Get All Vendors" "GET" "/api/pharmacy/vendors"
test_api "Get Batches by Medicine" "GET" "/api/pharmacy/stock/batches/medicine/1"

# Step 15: Pharmacy Dispensing
echo -e "${BLUE}=== 15. PHARMACY DISPENSING MODULE ===${NC}"
echo ""
test_api "Get Dispensing Records" "GET" "/api/pharmacy/dispensing/date-range?startDate=2026-01-01&endDate=2026-12-31"

# Step 16: Billing
echo -e "${BLUE}=== 16. BILLING MODULE ===${NC}"
echo ""
test_api "Get All Bills" "GET" "/api/bills?hospitalId=$HOSPITAL_ID"
test_api "Get Bills by Status" "GET" "/api/bills/status/PENDING?hospitalId=$HOSPITAL_ID"

# Step 17: Payments
echo -e "${BLUE}=== 17. PAYMENTS MODULE ===${NC}"
echo ""
test_api "Get All Payments" "GET" "/api/payments?hospitalId=$HOSPITAL_ID"
test_api "Get Payments by Method" "GET" "/api/payments/method/CASH?hospitalId=$HOSPITAL_ID"

# Step 18: Sub-Admins
echo -e "${BLUE}=== 18. SUB-ADMINS MODULE ===${NC}"
echo ""
test_api "Get All Sub-Admins" "GET" "/api/sub-admins?hospitalId=$HOSPITAL_ID"

# Step 19: Deletion Requests
echo -e "${BLUE}=== 19. DELETION REQUESTS MODULE ===${NC}"
echo ""
test_api "Get Pending Deletion Requests" "GET" "/api/deletion-requests/pending"
test_api "Get Pending Count" "GET" "/api/deletion-requests/pending-count"

# Step 20: Permissions
echo -e "${BLUE}=== 20. PERMISSIONS MODULE ===${NC}"
echo ""
test_api "Get All Permissions" "GET" "/api/admin/permissions"

# Step 21: IPD - Wards
echo -e "${BLUE}=== 21. IPD - WARDS MODULE ===${NC}"
echo ""
test_api "Get All Wards" "GET" "/api/ipd/wards"

# Create a test ward
WARD_DATA="{
  \"wardNumber\": \"W-TEST-${TIMESTAMP}\",
  \"wardName\": \"Test Ward\",
  \"wardType\": \"GENERAL\",
  \"totalBeds\": 10,
  \"floorNumber\": 1,
  \"department\": \"General Medicine\",
  \"isActive\": true,
  \"description\": \"Test ward for API testing\"
}"
test_api "Create Ward" "POST" "/api/ipd/wards" "$WARD_DATA" 201

# Get ward ID from response (assuming ward ID 1 exists or was just created)
test_api "Get Ward by ID" "GET" "/api/ipd/wards/1"
test_api "Get Beds by Ward" "GET" "/api/ipd/wards/1/beds"
test_api "Get Available Beds" "GET" "/api/ipd/wards/1/beds/available"

# Step 22: IPD - Admissions
echo -e "${BLUE}=== 22. IPD - ADMISSIONS MODULE ===${NC}"
echo ""
test_api "Get Active Admissions" "GET" "/api/ipd/admissions"

# Note: Creating admission requires valid patient, doctor, and bed IDs
# Uncomment and modify if you have test data:
# ADMISSION_DATA="{
#   \"patientId\": 1,
#   \"doctorId\": 1,
#   \"bedId\": 1,
#   \"admissionDate\": \"2026-03-05\",
#   \"expectedDischargeDate\": \"2026-03-10\",
#   \"admissionType\": \"EMERGENCY\",
#   \"reasonForAdmission\": \"Test admission\",
#   \"diagnosis\": \"Test diagnosis\",
#   \"notes\": \"Test notes\"
# }"
# test_api "Admit Patient" "POST" "/api/ipd/admissions?userId=1" "$ADMISSION_DATA" 201

# Step 23: IPD - Nursing Notes
echo -e "${BLUE}=== 23. IPD - NURSING NOTES MODULE ===${NC}"
echo ""

# Note: Creating nursing notes requires valid admission ID
# Uncomment and modify if you have test data:
# NURSING_NOTE_DATA="{
#   \"admissionId\": 1,
#   \"noteDateTime\": \"2026-03-05T10:00:00\",
#   \"vitalSigns\": \"BP: 120/80, Pulse: 72, Temp: 98.6F\",
#   \"observations\": \"Patient stable and comfortable\",
#   \"careProvided\": \"Routine care provided\",
#   \"medicationsAdministered\": \"Paracetamol 500mg\",
#   \"intakeOutput\": \"Intake: 1500ml, Output: 1200ml\",
#   \"notes\": \"Test nursing note\"
# }"
# test_api "Add Nursing Note" "POST" "/api/ipd/nursing/notes?userId=1" "$NURSING_NOTE_DATA" 201

# Step 24: IPD - Billing
echo -e "${BLUE}=== 24. IPD - BILLING MODULE ===${NC}"
echo ""

# Note: Generating IPD bill requires valid admission ID
# Uncomment and modify if you have test data:
# test_api "Generate IPD Bill" "POST" "/api/ipd/billing/generate?admissionId=1&userId=1&fromDate=2026-03-05&toDate=2026-03-10"

# Step 25: Day Care Module
echo -e "${BLUE}=== 25. DAY CARE MODULE ===${NC}"
echo ""

test_api "Get Active Day Care Admissions" "GET" "/api/daycare/active"
test_api "Get Day Care by Date Range" "GET" "/api/daycare/date-range?startDate=2026-01-01&endDate=2026-12-31"

# Create a test day care admission
# Note: Requires valid patient and doctor IDs
DAYCARE_ADMISSION_DATA="{
  \"patientId\": 6,
  \"doctorId\": 1,
  \"procedureType\": \"IV_THERAPY\",
  \"chiefComplaint\": \"Dehydration requiring IV fluids\",
  \"totalCharges\": 2500.00,
  \"notes\": \"Test day care admission\"
}"
test_api "Admit Patient to Day Care" "POST" "/api/daycare/admit?userId=4" "$DAYCARE_ADMISSION_DATA" 201

# Get the day care ID (assuming ID 1 or use the response from above)
test_api "Get Day Care by ID" "GET" "/api/daycare/1"
test_api "Get Day Care by Patient" "GET" "/api/daycare/patient/6"

# Enter diagnosis for day care
DIAGNOSIS_DATA="{
  \"chiefComplaint\": \"Dehydration\",
  \"medicalHistory\": \"No significant medical history\",
  \"drugHistory\": \"No known drug allergies\",
  \"onExamination\": \"Patient appears dehydrated, vitals stable\",
  \"diagnosis\": \"Acute dehydration\",
  \"treatmentGiven\": \"IV fluids 1000ml normal saline\",
  \"advice\": \"Maintain adequate hydration\",
  \"prescription\": \"ORS sachets, plenty of fluids\"
}"
test_api "Enter Diagnosis" "PATCH" "/api/daycare/1/diagnosis" "$DIAGNOSIS_DATA"

# Discharge patient from day care
DISCHARGE_DATA="{
  \"dischargeSummary\": \"Patient responded well to IV therapy. Hydration status improved. Discharged in stable condition.\",
  \"followUpDate\": \"2026-03-12\",
  \"notes\": \"Follow up if symptoms persist\",
  \"paymentStatus\": \"PAID\",
  \"totalCharges\": 2500.00
}"
test_api "Discharge Patient from Day Care" "PATCH" "/api/daycare/1/discharge?userId=4" "$DISCHARGE_DATA"

# Summary
echo ""
echo -e "${YELLOW}========================================${NC}"
echo -e "${YELLOW}TEST SUMMARY${NC}"
echo -e "${YELLOW}========================================${NC}"
echo -e "Total Tests: ${TOTAL_TESTS}"
echo -e "${GREEN}Passed: ${PASSED_TESTS}${NC}"
echo -e "${RED}Failed: ${FAILED_TESTS}${NC}"
echo ""

if [ $FAILED_TESTS -eq 0 ]; then
    echo -e "${GREEN}✓ ALL TESTS PASSED!${NC}"
    echo -e "${GREEN}Backend is fully operational.${NC}"
    exit 0
else
    echo -e "${RED}✗ SOME TESTS FAILED${NC}"
    echo -e "${YELLOW}Please check the failed tests above.${NC}"
    exit 1
fi
