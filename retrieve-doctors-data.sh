#!/bin/bash

# Script to retrieve all doctor data from PostgreSQL database
# Database: hms_db, Schema: hms, User: hmsadmin

echo "=========================================="
echo "Retrieving All Doctor Data"
echo "=========================================="
echo ""

# Database connection details
DB_NAME="hms_db"
DB_USER="hmsadmin"
DB_HOST="localhost"
DB_PORT="5432"

# Option 1: Display in terminal (formatted)
echo "Option 1: Displaying data in terminal..."
echo ""
PGPASSWORD=hms123 psql -h $DB_HOST -p $DB_PORT -U $DB_USER -d $DB_NAME << 'EOF'
\x auto
SELECT 
    d.id as doctor_id,
    d.user_id,
    u.username,
    u.email,
    u.first_name,
    u.last_name,
    u.mobile,
    u.status,
    d.specialization,
    d.qualification,
    d.experience_years,
    d.consultation_fee,
    d.registration_number,
    d.is_available,
    d.max_appointments_per_day,
    u.hospital_id
FROM 
    hms.doctors d
INNER JOIN 
    hms.users u ON d.user_id = u.id
ORDER BY 
    d.id;
EOF

echo ""
echo "=========================================="
echo "Export Options:"
echo "=========================================="
echo ""
echo "Option 2: Export to CSV file"
echo "Run this command:"
echo ""
echo "PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -c \"\\copy (SELECT d.id as doctor_id, d.user_id, u.username, u.email, u.first_name, u.last_name, u.mobile, u.status, d.specialization, d.qualification, d.experience_years, d.consultation_fee, d.registration_number, d.is_available, d.max_appointments_per_day, u.hospital_id FROM hms.doctors d INNER JOIN hms.users u ON d.user_id = u.id ORDER BY d.id) TO 'doctors_data.csv' CSV HEADER\""
echo ""
echo "Option 3: Export to JSON format"
echo "Run this command:"
echo ""
echo "PGPASSWORD=hms123 psql -h localhost -U hmsadmin -d hms_db -t -c \"SELECT json_agg(row_to_json(t)) FROM (SELECT d.id as doctor_id, d.user_id, u.username, u.email, u.first_name, u.last_name, u.mobile, u.status, d.specialization, d.qualification, d.experience_years, d.consultation_fee, d.registration_number, d.is_available, d.max_appointments_per_day, u.hospital_id FROM hms.doctors d INNER JOIN hms.users u ON d.user_id = u.id ORDER BY d.id) t\" > doctors_data.json"
echo ""
echo "=========================================="
echo "IMPORTANT SECURITY NOTE:"
echo "=========================================="
echo "Passwords are encrypted (hashed) in the database."
echo "You cannot retrieve plain text passwords."
echo "If you need to reset a password, use the application's"
echo "password reset functionality or update it directly."
echo "=========================================="
