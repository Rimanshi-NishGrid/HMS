-- Remove chief_complaint column from appointments table
-- Chief complaint should only be in opd_visits table (filled during consultation)

-- Check if column exists before dropping
DO $$ 
BEGIN
    IF EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'appointments' 
        AND column_name = 'chief_complaint'
    ) THEN
        ALTER TABLE appointments DROP COLUMN chief_complaint;
        RAISE NOTICE 'Column chief_complaint dropped from appointments table';
    ELSE
        RAISE NOTICE 'Column chief_complaint does not exist in appointments table';
    END IF;
END $$;
