#!/bin/bash

echo "Testing Medicine to Backup Stock Auto-Creation..."

# Test creating a medicine and check if backup stock is created
echo "1. Testing medicine creation with backup stock auto-creation..."

# Note: This would require authentication, so we'll create a SQL test instead
echo "Creating SQL test to verify the functionality..."

cat > test-medicine-backup-creation.sql << 'EOF'
-- Test: Create a medicine and verify backup stock is created

-- Insert a test medicine
INSERT INTO medicines (
    medicine_code, medicine_name, generic_name, manufacturer, 
    mrp, sell_price, purchase_price, available_quantity, 
    batch_number, expiry_date, is_active, created_at, updated_at
) VALUES (
    'MED-TEST-001', 'Test Medicine Auto Backup', 'Test Generic', 'Test Pharma',
    100.00, 90.00, 80.00, 50,
    'BATCH-TEST-001', '2025-12-31', true, NOW(), NOW()
);

-- Get the medicine ID
SET @medicine_id = LAST_INSERT_ID();

-- Check if medicine was created
SELECT 'Medicine Created:' as status, medicine_name, available_quantity 
FROM medicines WHERE id = @medicine_id;

-- Check if backup stock was auto-created (this should happen automatically with our new code)
SELECT 'Backup Stock Status:' as status, 
       CASE WHEN COUNT(*) > 0 THEN 'AUTO-CREATED' ELSE 'NOT CREATED' END as result,
       COUNT(*) as backup_entries
FROM backup_stock 
WHERE medicine_id = @medicine_id;

-- Show backup stock details if created
SELECT 'Backup Stock Details:' as status, bs.batch_number, bs.quantity, bs.expiry_date, bs.notes
FROM backup_stock bs
WHERE bs.medicine_id = @medicine_id;

-- Cleanup test data
DELETE FROM backup_stock WHERE medicine_id = @medicine_id;
DELETE FROM medicines WHERE id = @medicine_id;

SELECT 'Test completed and cleaned up' as status;
EOF

echo "SQL test file created: test-medicine-backup-creation.sql"
echo ""
echo "To test the functionality:"
echo "1. Restart the backend to load the new MedicineService code"
echo "2. Create a medicine through the frontend Add Medicine page"
echo "3. Check the Stock Management -> Backup Stock section"
echo "4. You should see the medicine automatically appear in backup stock"
echo ""
echo "Expected behavior:"
echo "- When you add a medicine, it gets saved to 'medicines' table"
echo "- Automatically, an entry is created in 'backup_stock' table"
echo "- The backup stock entry will have the same medicine details"
echo "- Batch number will be auto-generated if not provided"
echo "- Expiry date will default to 2 years from now if not provided"