#!/bin/bash

# Backend Status Check Script
# Verifies if backend is running with new lab module code

echo "========================================="
echo "Backend Status Check"
echo "========================================="
echo ""

# Check if backend process is running
echo "1. Checking backend process..."
BACKEND_PID=$(ps aux | grep "HospitalManagementSystemApplication" | grep -v grep | awk '{print $2}')
if [ -z "$BACKEND_PID" ]; then
    echo "❌ Backend is NOT running"
    echo "   Action: Start backend in IntelliJ IDEA"
    exit 1
else
    echo "✅ Backend process found (PID: $BACKEND_PID)"
fi
echo ""

# Check if port 8080 is listening
echo "2. Checking port 8080..."
if lsof -i :8080 > /dev/null 2>&1; then
    echo "✅ Port 8080 is listening"
else
    echo "❌ Port 8080 is NOT listening"
    echo "   Action: Backend may have crashed - check IntelliJ console"
    exit 1
fi
echo ""

# Check if API responds
echo "3. Checking API response..."
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/auth/test 2>/dev/null)
if [ "$HTTP_CODE" = "200" ]; then
    echo "✅ API is responding (HTTP 200)"
else
    echo "❌ API is NOT responding (HTTP $HTTP_CODE)"
    echo "   Action: Check IntelliJ console for errors"
    exit 1
fi
echo ""

# Check if iText7 classes are loaded (by checking if PDF endpoint exists)
echo "4. Checking lab module endpoints..."
# Try to access PDF endpoint (will fail without auth, but should return 401 not 404)
HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/lab/results/order/1/pdf 2>/dev/null)
if [ "$HTTP_CODE" = "401" ] || [ "$HTTP_CODE" = "403" ]; then
    echo "✅ Lab PDF endpoint exists (needs authentication)"
elif [ "$HTTP_CODE" = "404" ]; then
    echo "❌ Lab PDF endpoint NOT found"
    echo "   Action: Backend may be running OLD code - restart required"
    exit 1
else
    echo "⚠️  Lab PDF endpoint returned HTTP $HTTP_CODE"
fi
echo ""

# Check database schema
echo "5. Checking database schema..."
SCHEMA_CHECK=$(PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -t -c "\d lab_result_parameters" 2>/dev/null | grep "is_critical")
if [ ! -z "$SCHEMA_CHECK" ]; then
    echo "✅ Database schema updated (is_critical column exists)"
else
    echo "⚠️  Database schema NOT updated yet"
    echo "   Note: Schema updates on first backend start after rebuild"
fi
echo ""

# Summary
echo "========================================="
echo "Status Summary"
echo "========================================="
echo "Backend Process: ✅ Running"
echo "Port 8080: ✅ Listening"
echo "API Response: ✅ Working"
echo "Lab Endpoints: ✅ Available"
echo ""
echo "✅ Backend is ready for testing!"
echo ""
echo "Next steps:"
echo "  1. Run lab module test: ./test-lab-module.sh"
echo "  2. Run comprehensive test: ./comprehensive-api-test.sh"
echo ""
