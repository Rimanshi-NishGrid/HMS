#!/bin/bash

echo "========================================="
echo "Sales/POS Module Setup Script"
echo "========================================="
echo ""

# Database credentials
DB_USER="hmsadmin"
DB_PASS="hms123"
DB_NAME="hms_db"

echo "Step 1: Creating database tables..."
mysql -u$DB_USER -p$DB_PASS $DB_NAME < backend/create-purchase-sales-tables.sql

if [ $? -eq 0 ]; then
    echo "✅ Database tables created successfully!"
else
    echo "❌ Failed to create database tables"
    exit 1
fi

echo ""
echo "Step 2: Verifying tables..."
mysql -u$DB_USER -p$DB_PASS $DB_NAME -e "SHOW TABLES LIKE '%sales%';"
mysql -u$DB_USER -p$DB_PASS $DB_NAME -e "SHOW TABLES LIKE '%purchase%';"

echo ""
echo "========================================="
echo "✅ Setup Complete!"
echo "========================================="
echo ""
echo "Next steps:"
echo "1. Restart backend: cd backend && ./mvnw spring-boot:run"
echo "2. Restart frontend: cd frontend-admin && npm run dev"
echo "3. Access POS: http://localhost:5173/pharmacy/pos"
echo ""
echo "Happy Billing! 🎉"
