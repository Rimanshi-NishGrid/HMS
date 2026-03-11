-- SQL script to verify automatic backup stock creation

-- Check medicines table
SELECT 
    id,
    medicine_name,
    available_quantity,
    batch_number,
    expiry_date,
    created_at
FROM medicines 
WHERE is_active = true
ORDER BY created_at DESC
LIMIT 10;

-- Check backup_stock table
SELECT 
    bs.id,
    m.medicine_name,
    bs.batch_number,
    bs.quantity,
    bs.expiry_date,
    bs.is_active,
    bs.notes,
    bs.created_at
FROM backup_stock bs
JOIN medicines m ON bs.medicine_id = m.id
WHERE bs.is_active = true
ORDER BY bs.created_at DESC
LIMIT 10;

-- Check if backup stock exists for each medicine
SELECT 
    m.id as medicine_id,
    m.medicine_name,
    m.available_quantity as medicine_qty,
    bs.id as backup_stock_id,
    bs.quantity as backup_qty,
    CASE 
        WHEN bs.id IS NOT NULL THEN 'YES' 
        ELSE 'NO' 
    END as has_backup_stock
FROM medicines m
LEFT JOIN backup_stock bs ON m.id = bs.medicine_id AND bs.is_active = true
WHERE m.is_active = true
ORDER BY m.created_at DESC;