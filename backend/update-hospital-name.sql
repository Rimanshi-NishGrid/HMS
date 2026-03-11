-- Update hospital name to YASHOKALA NARAYAN HEALTH CENTRE
-- This will fix the hospital name in the database

UPDATE hms.hospitals 
SET name = 'YASHOKALA NARAYAN HEALTH CENTRE',
    address = 'Your Hospital Address Here',
    phone = '0000000000',
    email = 'info@yashokala.com'
WHERE id = 1;

-- Verify the update
SELECT id, name, address, phone, email FROM hms.hospitals WHERE id = 1;
