#!/bin/bash

# Test Permissions API
# This script tests if the permissions API is working correctly

echo "========================================="
echo "Testing Permissions API"
echo "========================================="
echo ""

# First, login to get a token
echo "Step 1: Login as admin to get token..."
LOGIN_RESPONSE=$(curl -s -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }')

echo "Login Response:"
echo "$LOGIN_RESPONSE" | jq '.'
echo ""

# Extract token
TOKEN=$(echo "$LOGIN_RESPONSE" | jq -r '.data.token')

if [ "$TOKEN" == "null" ] || [ -z "$TOKEN" ]; then
  echo "❌ Failed to get token. Please check admin credentials."
  exit 1
fi

echo "✅ Token obtained: ${TOKEN:0:20}..."
echo ""

# Get all permissions
echo "Step 2: Get all available permissions..."
PERMISSIONS_RESPONSE=$(curl -s -X GET "http://localhost:8080/api/admin/permissions" \
  -H "Authorization: Bearer $TOKEN")

echo "All Permissions:"
echo "$PERMISSIONS_RESPONSE" | jq '.'
echo ""

# Get user ID for nurse (you'll need to update this)
echo "Step 3: Get nurse user ID..."
echo "Please enter the nurse user ID (check from SuperAdmin Management page):"
read NURSE_USER_ID

if [ -z "$NURSE_USER_ID" ]; then
  echo "❌ No user ID provided. Exiting."
  exit 1
fi

# Get user permissions
echo ""
echo "Step 4: Get permissions for user ID: $NURSE_USER_ID..."
USER_PERMISSIONS_RESPONSE=$(curl -s -X GET "http://localhost:8080/api/admin/superadmin/$NURSE_USER_ID/permissions" \
  -H "Authorization: Bearer $TOKEN")

echo "User Permissions:"
echo "$USER_PERMISSIONS_RESPONSE" | jq '.'
echo ""

# Check if permissions were returned
PERMISSION_COUNT=$(echo "$USER_PERMISSIONS_RESPONSE" | jq '.data | length')

if [ "$PERMISSION_COUNT" == "null" ] || [ "$PERMISSION_COUNT" == "0" ]; then
  echo "❌ No permissions found for user. Please assign permissions first."
else
  echo "✅ Found $PERMISSION_COUNT permission(s) for user"
  echo ""
  echo "Permission Modules:"
  echo "$USER_PERMISSIONS_RESPONSE" | jq -r '.data[] | "  - \(.module) - \(.action)"'
fi

echo ""
echo "========================================="
echo "Test Complete"
echo "========================================="
