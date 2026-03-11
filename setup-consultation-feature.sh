#!/bin/bash

echo "========================================="
echo "Setting up Comprehensive Consultation Feature"
echo "========================================="
echo ""

# Step 1: Database Migration
echo "Step 1: Running database migration..."
echo "Please enter your MySQL root password when prompted:"
mysql -u root -p hms_db < backend/add-drug-history-column.sql

if [ $? -eq 0 ]; then
    echo "✓ Database migration completed successfully"
else
    echo "✗ Database migration failed"
    exit 1
fi

echo ""
echo "========================================="
echo "Setup Complete!"
echo "========================================="
echo ""
echo "Next steps:"
echo "1. Restart the backend server"
echo "2. Frontend is ready - no restart needed"
echo "3. Login as doctor (doc1/mypass)"
echo "4. Go to Patients tab and select a patient"
echo "5. Click 'Start / Continue Consultation'"
echo ""
echo "See COMPREHENSIVE_CONSULTATION_IMPLEMENTATION.md for full details"
