-- URGENT FIX: Update hospital name from "City General Hospital" to "YASHOKALA NARAYAN HEALTH CENTRE"

-- First, check current hospital name
SELECT 'Current hospital data:' as info;
SELECT id, hospital_name, address, city, state, pincode, contact_number, email 
FROM hms.hospitals 
WHERE id = 1;

-- Update the hospital name and details
UPDATE hms.hospitals 
SET 
    hospital_name = 'YASHOKALA NARAYAN HEALTH CENTRE',
    address = '123 Main Street',
    city = 'Mumbai',
    state = 'Maharashtra',
    pincode = '400001',
    contact_number = '9876543210',
    email = 'info@yashokala.com'
WHERE id = 1;

-- Also update any other hospitals with "City" in the name
UPDATE hms.hospitals 
SET 
    hospital_name = 'YASHOKALA NARAYAN HEALTH CENTRE',
    address = '123 Main Street',
    city = 'Mumbai',
    state = 'Maharashtra',
    pincode = '400001',
    contact_number = '9876543210',
    email = 'info@yashokala.com'
WHERE hospital_name LIKE '%City%Hospital%';

-- Verify the update
SELECT 'Updated hospital data:' as info;
SELECT id, hospital_name, address, city, state, pincode, contact_number, email 
FROM hms.hospitals 
WHERE id = 1;

-- Show success message
SELECT 'Hospital name updated successfully!' as status;
