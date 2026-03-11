#!/bin/bash

echo "Stopping backend..."
pkill -f "HospitalManagementSystemApplication" || echo "Backend not running"

sleep 3

echo "Starting backend..."
cd /home/sharedproject/hms/backend
nohup ./mvnw spring-boot:run > /dev/null 2>&1 &

echo "Waiting for backend to start (30 seconds)..."
sleep 30

echo "Testing IPD APIs..."
./test-ipd-module.sh
