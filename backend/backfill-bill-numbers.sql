-- Backfill bill numbers for existing appointments that don't have them
-- This script generates bill numbers in the format: YAS-B-2026-00001

DO $$
DECLARE
    appointment_record RECORD;
    hospital_prefix VARCHAR(3);
    current_year INT;
    year_prefix VARCHAR(20);
    max_bill_number VARCHAR(50);
    next_number BIGINT;
    new_bill_number VARCHAR(50);
BEGIN
    -- Get current year
    current_year := EXTRACT(YEAR FROM CURRENT_DATE);
    
    -- Loop through all appointments without bill numbers
    FOR appointment_record IN 
        SELECT a.id, h.hospital_name
        FROM hms.appointments a
        JOIN hms.patients p ON a.patient_id = p.id
        JOIN hms.hospitals h ON p.hospital_id = h.id
        WHERE a.bill_number IS NULL
        ORDER BY a.id ASC
    LOOP
        -- Get first 3 letters of hospital name
        hospital_prefix := UPPER(SUBSTRING(appointment_record.hospital_name, 1, 3));
        
        -- Create year prefix: YAS-B-2026-
        year_prefix := hospital_prefix || '-B-' || current_year || '-';
        
        -- Find max bill number with this prefix
        SELECT MAX(bill_number) INTO max_bill_number
        FROM hms.appointments
        WHERE bill_number LIKE year_prefix || '%';
        
        -- Calculate next number
        IF max_bill_number IS NULL THEN
            next_number := 1;
        ELSE
            -- Extract number part from bill number (e.g., "YAS-B-2026-00013" -> 13)
            next_number := CAST(SUBSTRING(max_bill_number FROM '[0-9]+$') AS BIGINT) + 1;
        END IF;
        
        -- Format new bill number: YAS-B-2026-00001
        new_bill_number := year_prefix || LPAD(next_number::TEXT, 5, '0');
        
        -- Update the appointment
        UPDATE hms.appointments
        SET bill_number = new_bill_number
        WHERE id = appointment_record.id;
        
        RAISE NOTICE 'Updated appointment % with bill number: %', appointment_record.id, new_bill_number;
    END LOOP;
    
    RAISE NOTICE 'Backfill complete!';
END $$;

-- Verify the results
SELECT id, consultation_number, bill_number, appointment_date
FROM hms.appointments
ORDER BY id DESC
LIMIT 10;
