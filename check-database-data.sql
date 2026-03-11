-- Check if there are medicines in the database
SELECT COUNT(*) as medicine_count FROM medicines;

-- Check if there are any backup stock entries
SELECT COUNT(*) as backup_stock_count FROM backup_stock;

-- Check if there are any counter stock entries  
SELECT COUNT(*) as counter_stock_count FROM counter_stock;

-- Show sample medicines if any exist
SELECT id, medicine_name, manufacturer, mrp, sell_price, stock_quantity 
FROM medicines 
LIMIT 5;

-- Show sample backup stock if any exists
SELECT bs.id, m.medicine_name, bs.batch_number, bs.quantity, bs.expiry_date, bs.selling_price
FROM backup_stock bs
JOIN medicines m ON bs.medicine_id = m.id
WHERE bs.is_active = true
LIMIT 5;

-- Show sample counter stock if any exists
SELECT cs.id, m.medicine_name, cs.batch_number, cs.quantity, cs.expiry_date, cs.selling_price
FROM counter_stock cs
JOIN medicines m ON cs.medicine_id = m.id
WHERE cs.is_active = true
LIMIT 5;