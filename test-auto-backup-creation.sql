-- Test automatic backup stock creation for new medicines

-- First, let's see current state
SELECT 'Current Medicines Count' as status, COUNT(*) as count FROM medicines WHERE is_active = true;
SELECT 'Current Backup Stock Count' as status, COUNT(*) as count FROM backup_stock WHERE is_active = true;

-- Insert a test medicine manually (simulating what the MedicineService should do)
INSERT INTO medicines (
    medicine_code, medicine_name, generic_name, manufacturer, 
    mrp, sell_price, purchase_price, available_quantity, 
    batch_number, expiry_date, is_active, created_at, updated_at
) VALUES (
    'MED-AUTO-TEST-001', 'Auto Test Medicine', 'Auto Generic', 'Auto Pharma',
    150.00, 135.00, 120.00, 75,
    'BATCH-AUTO-001', '2025-12-31', true, NOW(), NOW()
);

-- Get the medicine ID
SET @test_medicine_id = LAST_INSERT_ID();

-- Manually create backup stock (simulating what our enhanced MedicineService should do automatically)
INSERT INTO backup_stock (
    medicine_id, 
    batch_number, 
    quantity, 
    expiry_date, 
    purchase_price, 
    selling_price, 
    mrp, 
    is_active, 
    notes,
    created_at,
    updated_at
) VALUES (
    @test_medicine_id,
    'BATCH-AUTO-001',
    75,
    '2025-12-31',
    120.00,
    135.00,
    150.00,
    true,
    'Auto-created from medicine entry',
    NOW(),
    NOW()
);

-- Verify the creation
SELECT 'Test Medicine Created' as status, medicine_name, available_quantity 
FROM medicines WHERE id = @test_medicine_id;

SELECT 'Test Backup Stock Created' as status, batch_number, quantity, notes
FROM backup_stock WHERE medicine_id = @test_medicine_id;

-- Check final counts
SELECT 'Final Medicines Count' as status, COUNT(*) as count FROM medicines WHERE is_active = true;
SELECT 'Final Backup Stock Count' as status, COUNT(*) as count FROM backup_stock WHERE is_active = true;

-- Show all backup stock entries
SELECT 
    m.medicine_name,
    bs.batch_number,
    bs.quantity,
    bs.expiry_date,
    bs.notes,
    bs.created_at
FROM backup_stock bs
JOIN medicines m ON bs.medicine_id = m.id
WHERE bs.is_active = true
ORDER BY bs.created_at DESC;