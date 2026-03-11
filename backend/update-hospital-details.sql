-- Update hospital details

UPDATE hms.hospitals 
SET 
    hospital_name = 'YASHOKALA NARAYAN HEALTH CENTRE',
    address = 'Muzaffarpur',
    city = 'Muzaffarpur',
    state = 'Bihar',
    pincode = '',
    contact_number = '0000000000',
    email = 'info@yashokala.com'
WHERE id = 1;

-- Verify the update
SELECT id, hospital_name, address, city, state, pincode, contact_number, email 
FROM hms.hospitals 
WHERE id = 1;
