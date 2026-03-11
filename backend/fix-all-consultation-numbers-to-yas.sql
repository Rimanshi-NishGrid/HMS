-- Fix all consultation numbers to use YAS prefix

-- Update all CIT prefixes to YAS
UPDATE hms.appointments 
SET consultation_number = REPLACE(consultation_number, 'CIT-', 'YAS-')
WHERE consultation_number LIKE 'CIT-%';

-- Verify the update
SELECT 'Updated consultation numbers:' as info;
SELECT id, appointment_date, consultation_number, status 
FROM hms.appointments 
ORDER BY appointment_date DESC 
LIMIT 20;

SELECT 'Total appointments with YAS prefix:' as info;
SELECT COUNT(*) as total_yas_appointments
FROM hms.appointments 
WHERE consultation_number LIKE 'YAS-%';
