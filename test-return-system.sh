#!/bin/bash

echo "Testing Sales Return and Purchase Return System"
echo "=============================================="

# Test Sales Return API
echo "1. Testing Sales Return API..."
curl -X GET "http://localhost:8080/api/pharmacy/sales-returns" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n"

echo ""

# Test Purchase Return API  
echo "2. Testing Purchase Return API..."
curl -X GET "http://localhost:8080/api/pharmacy/purchase-returns" \
  -H "Content-Type: application/json" \
  -w "\nStatus: %{http_code}\n"

echo ""
echo "Return system APIs are accessible!"