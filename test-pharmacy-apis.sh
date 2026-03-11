#!/bin/bash

echo "Testing Pharmacy APIs..."

# Test if backend is running
echo "1. Testing backend health..."
curl -s http://localhost:8080/actuator/health 2>/dev/null || echo "Backend not responding"

echo -e "\n2. Testing medicine API (should return 403 without auth)..."
curl -s -X GET "http://localhost:8080/api/medicines" -H "Content-Type: application/json" | head -1

echo -e "\n3. Testing vendor API (should return 403 without auth)..."
curl -s -X GET "http://localhost:8080/api/pharmacy/vendors" -H "Content-Type: application/json" | head -1

echo -e "\n4. Testing stock management API (should return 403 without auth)..."
curl -s -X GET "http://localhost:8080/api/pharmacy/stock-management/counter" -H "Content-Type: application/json" | head -1

echo -e "\n5. Testing backup stock API (should return 403 without auth)..."
curl -s -X GET "http://localhost:8080/api/pharmacy/stock-management/backup" -H "Content-Type: application/json" | head -1

echo -e "\nNote: All APIs should return 403 Forbidden without proper authentication."
echo "This is expected behavior. The frontend needs to be logged in to access these APIs."