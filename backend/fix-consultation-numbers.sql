-- Fix consultation numbers to use correct hospital prefix (YAS for Yashokala)
-- This will regenerate all consultation numbers with the correct prefix

-- First, check current hospital name
SELECT id, hospital_name FROM hospitals;

-- Update hospital name if needed (uncomment if hospital name is wrong)
-- UPDATE hospitals SET hospital_name = 'Yashokala Narayan Health Centre' WHERE id = 1;

-- Clear existing consultation numbers
UPDATE appointments SET consultation_number = NULL;

-- Regenerate consultation numbers with correct prefix
DO $$
DECLARE
    rec RECORD;
    hospital_prefix VARCHAR(3);
    appointment_year INT;
    counter INT := 1;
BEGIN
    FOR rec IN 
        SELECT a.id, h.hospital_name, EXTRACT(YEAR FROM a.appointment_date) as year
        FROM appointments a
        JOIN patients p ON a.patient_id = p.id
        JOIN hospitals h ON p.hospital_id = h.id
        WHERE a.consultation_number IS NULL
        ORDER BY a.appointment_date, a.id
    LOOP
        -- Get first 3 letters of hospital name in uppercase
        hospital_prefix := UPPER(SUBSTRING(rec.hospital_name FROM 1 FOR 3));
        appointment_year := rec.year;
        
        -- Update appointment with consultation number
        UPDATE appointments 
        SET consultation_number = hospital_prefix || '-' || appointment_year || '-' || LPAD(counter::TEXT, 5, '0')
        WHERE id = rec.id;
        
        counter := counter + 1;
    END LOOP;
END $$;

-- Verify the consultation numbers now have YAS prefix
SELECT id, consultation_number, appointment_date 
FROM appointments 
ORDER BY appointment_date
LIMIT 20;

-- Show hospital name to confirm
SELECT id, hospital_name, UPPER(SUBSTRING(hospital_name FROM 1 FOR 3)) as prefix
FROM hospitals;
