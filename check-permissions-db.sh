#!/bin/bash

# Check if permissions exist in database
# Run this from the backend directory

echo "Checking permissions in database..."
echo ""

# You need to replace these with your actual database credentials
DB_USER="root"
DB_PASS="root"
DB_NAME="hms"

# Check if permissions table has OPD permissions
mysql -u$DB_USER -p$DB_PASS $DB_NAME -e "SELECT * FROM permissions WHERE module = 'OPD';"

echo ""
echo "If the above is empty, permissions don't exist!"
echo "Run the initialization to create them."
