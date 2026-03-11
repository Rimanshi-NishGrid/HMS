#!/bin/bash

echo "=== Testing Medicine & Vendor APIs ==="
echo ""

# Test 1: Create Medicine
echo "1. Testing Create Medicine..."
curl -X POST http://localhost:8080/api/medicines \
  -H "Content-Type: application/json" \
  -d '{
    "medicineCode": "TEST001",
    "medicineName": "Test Medicine",
    "genericName": "Test Generic",
    "category": "TABLET",
    "manufacturer": "Test Pharma",
    "unitPrice": 50.00,
    "availableQuantity": 100,
    "composition": "Test composition",
    "storageConditions": "Store in cool place",
    "manufacturingDate": "2024-01-01",
    "expiryDate": "2026-01-01",
    "isActive": true
  }'
echo ""
echo ""

# Test 2: Get All Medicines
echo "2. Testing Get All Medicines..."
curl -X GET http://localhost:8080/api/medicines
echo ""
echo ""

# Test 3: Create Vendor (requires userId)
echo "3. Testing Create Vendor..."
curl -X POST "http://localhost:8080/api/pharmacy/vendors?userId=1" \
  -H "Content-Type: application/json" \
  -d '{
    "vendorCode": "VTEST001",
    "vendorName": "Test Vendor",
    "contactPerson": "John Doe",
    "phone": "9876543210",
    "email": "test@vendor.com",
    "address": "123 Test St",
    "city": "Mumbai",
    "state": "Maharashtra",
    "pincode": "400001",
    "paymentTerms": "NET_30",
    "creditDays": 30,
    "isActive": true
  }'
echo ""
echo ""

# Test 4: Get All Vendors
echo "4. Testing Get All Vendors..."
curl -X GET http://localhost:8080/api/pharmacy/vendors
echo ""
echo ""

echo "=== Tests Complete ==="
