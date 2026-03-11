-- Quick fix: Create backup stock for existing medicines to show immediate results

-- Create backup stock for all existing medicines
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
)
SELECT 
    m.id,
    COALESCE(m.batch_number, CONCAT('BATCH-', m.id)) as batch_number,
    COALESCE(m.available_quantity, m.stock_quantity, 50) as quantity,
    COALESCE(m.expiry_date, CURRENT_DATE + INTERVAL '1 year') as expiry_date,
    COALESCE(m.purchase_price, m.mrp * 0.8) as purchase_price,
    COALESCE(m.sell_price, m.mrp * 0.9) as selling_price,
    COALESCE(m.mrp, 100.00) as mrp,
    true,
    'Created for testing - will be auto-created for new medicines',
    NOW(),
    NOW()
FROM medicines m
WHERE m.is_active = true 
AND NOT EXISTS (
    SELECT 1 FROM backup_stock bs 
    WHERE bs.medicine_id = m.id AND bs.is_active = true
);

-- Show results
SELECT COUNT(*) as backup_entries_created FROM backup_stock WHERE is_active = true;