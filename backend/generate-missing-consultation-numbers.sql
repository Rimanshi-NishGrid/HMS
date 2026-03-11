-- Generate consultation numbers for appointments that don't have them
-- Format: YAS-YYYY-NNNNN

DO $$
DECLARE
    appointment_record RECORD;
    hospital_name_val TEXT;
    hospital_prefix TEXT;
    year_part TEXT;
    sequence_num INTEGER;
    new_consultation_number TEXT;
BEGIN
    -- Get hospital name (assuming hospital_id = 1)
    SELECT hospital_name INTO hospital_name_val FROM hms.hospitals WHERE id = 1;
    
    -- Get first 3 letters of hospital name
    hospital_prefix := UPPER(SUBSTRING(hospital_name_val FROM 1 FOR 3));
    
    RAISE NOTICE 'Hospital: %, Prefix: %', hospital_name_val, hospital_prefix;
    
    -- Initialize sequence counter
    sequence_num := 0;
    
    -- Loop through appointments without consultation numbers, ordered by date
    FOR appointment_record IN 
        SELECT id, appointment_date 
        FROM hms.appointments 
        WHERE consultation_number IS NULL 
        ORDER BY appointment_date ASC, appointment_time ASC
    LOOP
        -- Increment sequence
        sequence_num := sequence_num + 1;
        
        -- Get year from appointment date
        year_part := EXTRACT(YEAR FROM appointment_record.appointment_date)::TEXT;
        
        -- Generate consultation number: PREFIX-YEAR-SEQUENCE (5 digits)
        new_consultation_number := hospital_prefix || '-' || year_part || '-' || LPAD(sequence_num::TEXT, 5, '0');
        
        -- Update the appointment
        UPDATE hms.appointments 
        SET consultation_number = new_consultation_number 
        WHERE id = appointment_record.id;
        
        RAISE NOTICE 'Generated % for appointment ID %', new_consultation_number, appointment_record.id;
    END LOOP;
    
    RAISE NOTICE 'Total appointments updated: %', sequence_num;
END $$;

-- Verify the results
SELECT 'Generated consultation numbers:' as info;
SELECT id, appointment_date, consultation_number, status 
FROM hms.appointments 
ORDER BY appointment_date DESC 
LIMIT 20;
