#!/bin/bash

echo "========================================="
echo "Restarting Frontend Server"
echo "========================================="
echo ""

# Step 1: Stop any existing frontend process
echo "Step 1: Stopping existing frontend process on port 5173..."
lsof -ti:5173 | xargs kill -9 2>/dev/null && echo "✓ Stopped existing process" || echo "✓ No process was running"

echo ""
echo "Step 2: Starting frontend server..."
echo "Note: This will run in the foreground. Press Ctrl+C to stop."
echo ""

cd frontend-admin
npm run dev
