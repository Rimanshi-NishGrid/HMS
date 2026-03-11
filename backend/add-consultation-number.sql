-- Add consultation_number column to appointments table
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS consultation_number VARCHAR(50) UNIQUE;

-- Generate consultation numbers for existing appointments
-- Format: YAS-2026-00001, YAS-2026-00002, etc.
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
        -- Get first 3 letters of hospital name
        hospital_prefix := UPPER(SUBSTRING(rec.hospital_name FROM 1 FOR 3));
        appointment_year := rec.year;
        
        -- Update appointment with consultation number
        UPDATE appointments 
        SET consultation_number = hospital_prefix || '-' || appointment_year || '-' || LPAD(counter::TEXT, 5, '0')
        WHERE id = rec.id;
        
        counter := counter + 1;
    END LOOP;
END $$;

-- Verify the update
SELECT id, consultation_number, appointment_date 
FROM appointments 
ORDER BY appointment_date;
