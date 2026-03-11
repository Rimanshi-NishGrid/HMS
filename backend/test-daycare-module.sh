#!/bin/bash

BASE_URL="http://localhost:8080"
TOKEN=""
USER_ID=1
PATIENT_ID=1
DOCTOR_ID=1

echo "========================================"
echo "DAYCARE MODULE API TESTING"
echo "========================================"

# Function to make API calls
call_api() {
    local method=$1
    local endpoint=$2
    local data=$3
    local params=$4
    
    if [ "$method" = "GET" ]; then
        curl -s -X GET "$BASE_URL$endpoint$params" \
            -H "Authorization: Bearer $TOKEN" \
            -H "Content-Type: application/json"
    elif [ "$method" = "POST" ]; then
        curl -s -X POST "$BASE_URL$endpoint" \
            -H "Authorization: Bearer $TOKEN" \
            -H "Content-Type: application/json" \
            -d "$data"
    elif [ "$method" = "PATCH" ]; then
        curl -s -X PATCH "$BASE_URL$endpoint" \
            -H "Authorization: Bearer $TOKEN" \
            -H "Content-Type: application/json" \
            -d "$data"
    fi
}

# First, login to get token
echo "1. Logging in to get access token..."
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin123"}')

TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*"' | cut -d'"' -f4)
USER_ID=$(echo $LOGIN_RESPONSE | grep -o '"id":[0-9]*' | cut -d':' -f2)

if [ -z "$TOKEN" ]; then
    echo "❌ Login failed!"
    echo "Response: $LOGIN_RESPONSE"
    exit 1
fi

echo "✅ Login successful! Token: ${TOKEN:0:20}..."

# Test 1: Get active admissions (should be empty initially)
echo -e "\n2. Testing GET /api/daycare/active"
response=$(call_api "GET" "/api/daycare/active")
echo "Response: $response"
if echo "$response" | grep -q '"success":true'; then
    echo "✅ GET active admissions successful"
else
    echo "❌ GET active admissions failed"
fi

# Test 2: Admit a patient
echo -e "\n3. Testing POST /api/daycare/admit"
ADMIT_DATA='{
    "patientId": 1,
    "doctorId": 1,
    "procedureType": "General Checkup",
    "chiefComplaint": "Patient has fever and headache",
    "totalCharges": 500.00,
    "notes": "Routine daycare admission"
}'

response=$(call_api "POST" "/api/daycare/admit?userId=$USER_ID" "$ADMIT_DATA")
echo "Response: $response"
if echo "$response" | grep -q '"success":true'; then
    echo "✅ Patient admission successful"
    DAYCARE_ID=$(echo "$response" | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
    echo "DayCare ID: $DAYCARE_ID"
else
    echo "❌ Patient admission failed"
fi

# Test 3: Get active admissions (should now have 1)
echo -e "\n4. Testing GET /api/daycare/active (after admission)"
response=$(call_api "GET" "/api/daycare/active")
echo "Response: $response"
if echo "$response" | grep -q '"success":true'; then
    echo "✅ GET active admissions successful"
    ACTIVE_COUNT=$(echo "$response" | grep -o '"id":[0-9]*' | wc -l)
    echo "Active admissions count: $ACTIVE_COUNT"
else
    echo "❌ GET active admissions failed"
fi

# Test 4: Enter diagnosis
if [ ! -z "$DAYCARE_ID" ]; then
    echo -e "\n5. Testing PATCH /api/daycare/$DAYCARE_ID/diagnosis"
    DIAGNOSIS_DATA='{
        "chiefComplaint": "Patient has fever and headache",
        "medicalHistory": "No significant medical history",
        "drugHistory": "No known drug allergies",
        "onExamination": "Temperature: 38.5°C, BP: 120/80 mmHg",
        "diagnosis": "Viral fever",
        "treatmentGiven": "Paracetamol 500mg TID",
        "advice": "Rest and hydration",
        "prescription": "Paracetamol 500mg - 3 times daily for 3 days"
    }'
    
    response=$(call_api "PATCH" "/api/daycare/$DAYCARE_ID/diagnosis" "$DIAGNOSIS_DATA")
    echo "Response: $response"
    if echo "$response" | grep -q '"success":true'; then
        echo "✅ Diagnosis entry successful"
    else
        echo "❌ Diagnosis entry failed"
    fi
fi

# Test 5: Get daycare by ID
if [ ! -z "$DAYCARE_ID" ]; then
    echo -e "\n6. Testing GET /api/daycare/$DAYCARE_ID"
    response=$(call_api "GET" "/api/daycare/$DAYCARE_ID")
    echo "Response: $response"
    if echo "$response" | grep -q '"success":true'; then
        echo "✅ GET daycare by ID successful"
    else
        echo "❌ GET daycare by ID failed"
    fi
fi

# Test 6: Discharge patient
if [ ! -z "$DAYCARE_ID" ]; then
    echo -e "\n7. Testing PATCH /api/daycare/$DAYCARE_ID/discharge"
    DISCHARGE_DATA='{
        "dischargeSummary": "Patient successfully treated for viral fever. Condition improved.",
        "followUpDate": "'$(date -d '+7 days' -I)'",
        "notes": "Patient advised to follow up if symptoms persist",
        "paymentStatus": "PAID",
        "totalCharges": 500.00
    }'
    
    response=$(call_api "PATCH" "/api/daycare/$DAYCARE_ID/discharge?userId=$USER_ID" "$DISCHARGE_DATA")
    echo "Response: $response"
    if echo "$response" | grep -q '"success":true'; then
        echo "✅ Patient discharge successful"
    else
        echo "❌ Patient discharge failed"
    fi
fi

# Test 7: Get admissions by patient
echo -e "\n8. Testing GET /api/daycare/patient/$PATIENT_ID"
response=$(call_api "GET" "/api/daycare/patient/$PATIENT_ID")
echo "Response: $response"
if echo "$response" | grep -q '"success":true'; then
    echo "✅ GET admissions by patient successful"
else
    echo "❌ GET admissions by patient failed"
fi

# Test 8: Get admissions by date range
echo -e "\n9. Testing GET /api/daycare/date-range"
TODAY=$(date -I)
response=$(call_api "GET" "/api/daycare/date-range?startDate=$TODAY&endDate=$TODAY")
echo "Response: $response"
if echo "$response" | grep -q '"success":true'; then
    echo "✅ GET admissions by date range successful"
else
    echo "❌ GET admissions by date range failed"
fi

echo -e "\n========================================"
echo "DAYCARE MODULE TESTING COMPLETED"
echo "========================================"
