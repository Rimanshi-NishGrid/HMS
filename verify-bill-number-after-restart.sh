#!/bin/bash

echo "========================================="
echo "Bill Number Verification Script"
echo "========================================="
echo ""

# Check if backend is running
echo "1. Checking if backend is running..."
if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1 || curl -s http://localhost:8080 > /dev/null 2>&1; then
    echo "   ✅ Backend is running on port 8080"
else
    echo "   ❌ Backend is NOT running!"
    echo "   Please start the backend in IntelliJ IDEA first"
    exit 1
fi

echo ""
echo "2. Checking database connection..."
if PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -c "SELECT 1" > /dev/null 2>&1; then
    echo "   ✅ Database connection successful"
else
    echo "   ❌ Cannot connect to database"
    exit 1
fi

echo ""
echo "3. Checking bill_number column..."
COLUMN_EXISTS=$(PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -t -c "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'appointments' AND column_name = 'bill_number';")
if [ "$COLUMN_EXISTS" -eq 1 ]; then
    echo "   ✅ bill_number column exists"
else
    echo "   ❌ bill_number column missing"
    exit 1
fi

echo ""
echo "4. Recent appointments:"
echo "   ----------------------------------------"
PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -c "SELECT id, bill_number, consultation_number, TO_CHAR(created_at, 'HH24:MI:SS') as time FROM hms.appointments ORDER BY id DESC LIMIT 5;" | head -10

echo ""
echo "5. Statistics:"
TOTAL=$(PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -t -c "SELECT COUNT(*) FROM hms.appointments;")
WITH_BILL=$(PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -t -c "SELECT COUNT(*) FROM hms.appointments WHERE bill_number IS NOT NULL;")
WITHOUT_BILL=$(PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -t -c "SELECT COUNT(*) FROM hms.appointments WHERE bill_number IS NULL;")

echo "   Total appointments:        $TOTAL"
echo "   With bill number:          $WITH_BILL"
echo "   Without bill number:       $WITHOUT_BILL"

echo ""
echo "========================================="
if [ "$WITH_BILL" -gt 0 ]; then
    echo "✅ SUCCESS! Bill numbers are working!"
    echo ""
    echo "Latest bill number format:"
    PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -t -c "SELECT bill_number FROM hms.appointments WHERE bill_number IS NOT NULL ORDER BY id DESC LIMIT 1;"
else
    echo "⚠️  No appointments with bill numbers yet"
    echo ""
    echo "Next steps:"
    echo "1. Make sure you RESTARTED the backend"
    echo "2. Create a NEW appointment"
    echo "3. Run this script again"
fi
echo "========================================="
