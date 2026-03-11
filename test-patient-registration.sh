#!/bin/bash

# Test Patient Registration
echo "Testing Patient Registration..."

# Generate a unique phone number
PHONE="98765$(date +%s | tail -c 6)"

# Login first to get token
echo "Logging in..."
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin1234"
  }')

TOKEN=$(echo $LOGIN_RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
  echo "❌ Login failed"
  echo "Response: $LOGIN_RESPONSE"
  exit 1
fi

echo "✅ Login successful"
echo "Token: ${TOKEN:0:20}..."

# Register new patient
echo ""
echo "Registering new patient with phone: $PHONE"

REGISTER_RESPONSE=$(curl -s -X POST "http://localhost:8080/api/patients?hospitalId=1" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d "{
    \"firstName\": \"Test\",
    \"lastName\": \"Patient\",
    \"dateOfBirth\": \"1990-01-15\",
    \"gender\": \"MALE\",
    \"bloodGroup\": \"O+\",
    \"phone\": \"$PHONE\",
    \"email\": \"test.patient@example.com\",
    \"address\": \"123 Test Street\",
    \"city\": \"Mumbai\",
    \"state\": \"Maharashtra\",
    \"pincode\": \"400001\",
    \"emergencyContactName\": \"Emergency Contact\",
    \"emergencyContactPhone\": \"9876543210\"
  }")

echo ""
echo "Registration Response:"
echo $REGISTER_RESPONSE | jq '.' 2>/dev/null || echo $REGISTER_RESPONSE

# Check if registration was successful
if echo $REGISTER_RESPONSE | grep -q '"success":true'; then
  echo ""
  echo "✅ Patient registration SUCCESSFUL"
  UHID=$(echo $REGISTER_RESPONSE | grep -o '"uhid":"[^"]*' | cut -d'"' -f4)
  PATIENT_ID=$(echo $REGISTER_RESPONSE | grep -o '"id":[0-9]*' | head -1 | cut -d':' -f2)
  echo "   UHID: $UHID"
  echo "   Patient ID: $PATIENT_ID"
  echo "   Phone: $PHONE"
else
  echo ""
  echo "❌ Patient registration FAILED"
  echo "Error: $(echo $REGISTER_RESPONSE | grep -o '"message":"[^"]*' | cut -d'"' -f4)"
fi
