#!/bin/bash

# Test script to verify doctor appointments endpoint
# Replace with actual doctor ID from your database

echo "Testing Doctor Appointments Endpoint"
echo "====================================="
echo ""

# Test for doctor_id = 1
echo "1. Fetching appointments for Doctor ID: 1"
curl -s "http://localhost:8080/api/appointments/doctor/1" | jq '.'
echo ""

# Test for doctor_id = 2
echo "2. Fetching appointments for Doctor ID: 2"
curl -s "http://localhost:8080/api/appointments/doctor/2" | jq '.'
echo ""

# Test for doctor_id = 3
echo "3. Fetching appointments for Doctor ID: 3"
curl -s "http://localhost:8080/api/appointments/doctor/3" | jq '.'
echo ""

echo "Test complete!"
