#!/bin/bash

echo "=== Testing Medicine & Vendor Creation with Auto-Generated Codes ==="
echo ""

# First, login to get a token
echo "1. Logging in to get authentication token..."
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }')

TOKEN=$(echo $LOGIN_RESPONSE | jq -r '.token')

if [ "$TOKEN" = "null" ] || [ -z "$TOKEN" ]; then
  echo "❌ Login failed. Response:"
  echo $LOGIN_RESPONSE | jq .
  exit 1
fi

echo "✅ Login successful. Token obtained."
echo ""

# Test Medicine Creation
echo "2. Testing Medicine Creation..."
MEDICINE_RESPONSE=$(curl -s -X POST "http://localhost:8080/api/medicines?hospitalId=1" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "medicineName": "Test Paracetamol",
    "genericName": "Acetaminophen",
    "category": "TABLET",
    "manufacturer": "Test Pharma Ltd",
    "unitPrice": 50.00,
    "availableQuantity": 100,
    "composition": "Paracetamol 500mg",
    "storageConditions": "Store in cool, dry place",
    "manufacturingDate": "2024-01-01",
    "expiryDate": "2026-01-01",
    "isActive": true
  }')

echo "Medicine Creation Response:"
echo $MEDICINE_RESPONSE | jq .
echo ""

MEDICINE_CODE=$(echo $MEDICINE_RESPONSE | jq -r '.data.medicineCode')
if [ "$MEDICINE_CODE" != "null" ] && [ ! -z "$MEDICINE_CODE" ]; then
  echo "✅ Medicine created successfully with code: $MEDICINE_CODE"
else
  echo "❌ Medicine creation failed or code not generated"
fi
echo ""

# Test Vendor Creation
echo "3. Testing Vendor Creation..."
VENDOR_RESPONSE=$(curl -s -X POST "http://localhost:8080/api/pharmacy/vendors?userId=1&hospitalId=1" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "vendorName": "Test Medical Supplies",
    "contactPerson": "John Doe",
    "phone": "9876543210",
    "email": "test@vendor.com",
    "address": "123 Test Street",
    "city": "Mumbai",
    "state": "Maharashtra",
    "pincode": "400001",
    "gstNumber": "27XXXXX1234X1Z5",
    "paymentTerms": "NET_30",
    "creditDays": 30,
    "isActive": true
  }')

echo "Vendor Creation Response:"
echo $VENDOR_RESPONSE | jq .
echo ""

VENDOR_CODE=$(echo $VENDOR_RESPONSE | jq -r '.data.vendorCode')
if [ "$VENDOR_CODE" != "null" ] && [ ! -z "$VENDOR_CODE" ]; then
  echo "✅ Vendor created successfully with code: $VENDOR_CODE"
else
  echo "❌ Vendor creation failed or code not generated"
fi
echo ""

echo "=== Test Complete ==="
echo ""
echo "Expected Code Formats:"
echo "  Medicine: YAS-MED-2026-XXXX or NIS-MED-2026-XXXX"
echo "  Vendor: YAS-VEN-2026-XXXX or NIS-VEN-2026-XXXX"
