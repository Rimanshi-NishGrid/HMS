-- Fix Day Care table schema to add audit columns
-- Run this script to add missing created_at and updated_at columns

-- Add audit columns if they don't exist
ALTER TABLE hms.day_care 
ADD COLUMN IF NOT EXISTS created_at TIMESTAMP,
ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;

-- Update existing records to have timestamps
UPDATE hms.day_care 
SET created_at = admission_time,
    updated_at = COALESCE(discharge_time, admission_time)
WHERE created_at IS NULL;

-- Verify the changes
SELECT column_name, data_type, is_nullable 
FROM information_schema.columns 
WHERE table_schema = 'hms' 
  AND table_name = 'day_care'
ORDER BY ordinal_position;
