#!/bin/bash

echo "=========================================="
echo "Testing Next Code Endpoints"
echo "=========================================="
echo ""

# Get auth token (using admin credentials)
echo "1. Getting auth token..."
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }' | grep -o '"token":"[^"]*' | cut -d'"' -f4)

if [ -z "$TOKEN" ]; then
  echo "❌ Failed to get auth token"
  exit 1
fi

echo "✅ Got auth token"
echo ""

# Test next medicine code
echo "2. Testing next medicine code endpoint..."
MEDICINE_CODE=$(curl -s -X GET "http://localhost:8080/api/medicines/next-code?hospitalId=1" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json")

echo "Response: $MEDICINE_CODE"
echo ""

# Test next vendor code
echo "3. Testing next vendor code endpoint..."
VENDOR_CODE=$(curl -s -X GET "http://localhost:8080/api/pharmacy/vendors/next-code?hospitalId=1" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json")

echo "Response: $VENDOR_CODE"
echo ""

echo "=========================================="
echo "Test Complete!"
echo "=========================================="
