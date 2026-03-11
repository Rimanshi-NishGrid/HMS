#!/bin/bash

# Test script to verify automatic backup stock creation when adding a medicine

echo "Testing automatic backup stock creation..."

# Add a new medicine
curl -X POST "http://localhost:8080/api/medicines?hospitalId=1" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -d '{
    "medicineName": "Test Medicine Auto Backup",
    "genericName": "Test Generic",
    "brand": "Test Brand",
    "category": "Tablet",
    "manufacturer": "Test Manufacturer",
    "batchNumber": "TEST-BATCH-001",
    "manufacturingDate": "2024-01-01",
    "expiryDate": "2026-01-01",
    "purchasePrice": 10.00,
    "mrp": 15.00,
    "sellPrice": 12.00,
    "gstPercentage": 18.00,
    "availableQuantity": 100,
    "rackNumber": "A1",
    "paymentStatus": "PAID",
    "patientCategory": "WALKING_CUSTOMER"
  }'

echo -e "\n\nMedicine added. Now checking backup stock..."

# Check if backup stock was created
curl -X GET "http://localhost:8080/api/pharmacy/stock-management/backup" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"

echo -e "\n\nTest completed!"