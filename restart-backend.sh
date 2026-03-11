#!/bin/bash

echo "========================================="
echo "Restarting Backend Server"
echo "========================================="
echo ""

# Step 1: Stop any existing backend process
echo "Step 1: Stopping existing backend process on port 8080..."
lsof -ti:8080 | xargs kill -9 2>/dev/null && echo "✓ Stopped existing process" || echo "✓ No process was running"

echo ""
echo "Step 2: Starting backend server..."
echo "Note: This will run in the foreground. Press Ctrl+C to stop."
echo ""

cd backend
./mvnw spring-boot:run
