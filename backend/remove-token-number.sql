-- Remove token_number column from appointments table
-- The consultation_number will be used instead

-- Drop the token_number column
ALTER TABLE appointments DROP COLUMN IF EXISTS token_number;

-- Verify the column is removed
SELECT column_name, data_type 
FROM information_schema.columns 
WHERE table_name = 'appointments' 
AND column_name = 'token_number';

-- Show remaining columns
SELECT column_name, data_type, character_maximum_length 
FROM information_schema.columns 
WHERE table_name = 'appointments' 
ORDER BY ordinal_position;
