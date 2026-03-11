-- Create backup stock entries for existing medicines that don't have backup stock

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
    m.id as medicine_id,
    CONCAT('BATCH-', m.id, '-', EXTRACT(EPOCH FROM NOW())) as batch_number,
    COALESCE(m.available_quantity, m.stock_quantity, 0) as quantity,
    COALESCE(m.expiry_date, CURRENT_DATE + INTERVAL '2 years') as expiry_date,
    m.purchase_price,
    m.sell_price as selling_price,
    m.mrp,
    true as is_active,
    'Auto-created for existing medicine' as notes,
    NOW() as created_at,
    NOW() as updated_at
FROM medicines m
WHERE m.is_active = true 
AND NOT EXISTS (
    SELECT 1 FROM backup_stock bs 
    WHERE bs.medicine_id = m.id AND bs.is_active = true
);

-- Check results
SELECT 
    'Backup Stock Created' as status,
    COUNT(*) as entries_created
FROM backup_stock 
WHERE notes = 'Auto-created for existing medicine';

-- Show the created entries
SELECT 
    m.medicine_name,
    bs.batch_number,
    bs.quantity,
    bs.expiry_date,
    bs.notes
FROM backup_stock bs
JOIN medicines m ON bs.medicine_id = m.id
WHERE bs.notes = 'Auto-created for existing medicine'
ORDER BY m.medicine_name;