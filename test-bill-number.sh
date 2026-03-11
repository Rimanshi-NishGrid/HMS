#!/bin/bash

# Test script to verify bill number generation
# This will check if new appointments get bill numbers

echo "=== Testing Bill Number Generation ==="
echo ""
echo "1. Database column check:"
PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -c "SELECT column_name, data_type FROM information_schema.columns WHERE table_name = 'appointments' AND column_name = 'bill_number';"

echo ""
echo "2. Check existing appointments with bill numbers:"
PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -c "SELECT id, consultation_number, bill_number, appointment_date FROM hms.appointments ORDER BY id DESC LIMIT 5;"

echo ""
echo "3. Count appointments with and without bill numbers:"
PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -c "SELECT COUNT(*) as total_appointments, COUNT(bill_number) as with_bill_number, COUNT(*) - COUNT(bill_number) as without_bill_number FROM hms.appointments;"

echo ""
echo "=== Test Complete ==="
echo ""
echo "Next steps:"
echo "1. Create a new appointment at: http://localhost:5173/admin/appointments/book"
echo "2. Check the receipt - it should show a bill number like: YAS-B-2026-00001"
echo "3. Each new appointment should increment: YAS-B-2026-00002, YAS-B-2026-00003, etc."
