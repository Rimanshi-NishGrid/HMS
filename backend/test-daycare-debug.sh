#!/bin/bash

BASE_URL="http://localhost:8080"

echo "Testing Daycare Module..."

# Login first
login_response=$(curl -s -X POST "$BASE_URL/api/auth/login" \
    -H "Content-Type: application/json" \
    -d '{"username":"admin","password":"admin1234"}')

TOKEN=$(echo $login_response | jq -r '.data.token')
echo "Token: $TOKEN"

# Test 1: Get active admissions
echo -e "\n1. GET /api/daycare/active"
response=$(curl -s -X GET "$BASE_URL/api/daycare/active" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json")
echo "Response: $response"

# Test 2: Admit patient
echo -e "\n2. POST /api/daycare/admit"
DAYCARE_DATA='{
  "patientId": 6,
  "doctorId": 1,
  "procedureType": "IV_THERAPY",
  "chiefComplaint": "Dehydration requiring IV fluids",
  "totalCharges": 2500.00,
  "notes": "Test day care admission"
}'

response=$(curl -s -X POST "$BASE_URL/api/daycare/admit?userId=1" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d "$DAYCARE_DATA")
echo "Response: $response"

# Extract ID if successful
DAYCARE_ID=$(echo "$response" | jq -r '.data.id // empty')
echo "DayCare ID: $DAYCARE_ID"

if [ -z "$DAYCARE_ID" ]; then
    echo "Failed to create daycare admission"
    exit 1
fi

# Test 3: Get by ID
echo -e "\n3. GET /api/daycare/$DAYCARE_ID"
response=$(curl -s -X GET "$BASE_URL/api/daycare/$DAYCARE_ID" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json")
echo "Response: $response"

# Test 4: Enter diagnosis
echo -e "\n4. PATCH /api/daycare/$DAYCARE_ID/diagnosis"
DIAGNOSIS_DATA='{
  "chiefComplaint": "Dehydration",
  "medicalHistory": "No significant medical history",
  "drugHistory": "No known drug allergies",
  "onExamination": "Patient appears dehydrated, vitals stable",
  "diagnosis": "Acute dehydration",
  "treatmentGiven": "IV fluids 1000ml normal saline",
  "advice": "Maintain adequate hydration",
  "prescription": "ORS sachets, plenty of fluids"
}'

response=$(curl -s -X PATCH "$BASE_URL/api/daycare/$DAYCARE_ID/diagnosis" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d "$DIAGNOSIS_DATA")
echo "Response: $response"

# Test 5: Discharge
echo -e "\n5. PATCH /api/daycare/$DAYCARE_ID/discharge"
DISCHARGE_DATA='{
  "dischargeSummary": "Patient responded well to IV therapy. Hydration status improved. Discharged in stable condition.",
  "followUpDate": "2026-03-12",
  "notes": "Follow up if symptoms persist",
  "paymentStatus": "PAID",
  "totalCharges": 2500.00
}'

response=$(curl -s -X PATCH "$BASE_URL/api/daycare/$DAYCARE_ID/discharge?userId=1" \
    -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" \
    -d "$DISCHARGE_DATA")
echo "Response: $response"
