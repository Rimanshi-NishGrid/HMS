-- Add cancellation_reason column to appointments table
-- This will store the reason when an appointment is cancelled

ALTER TABLE appointments 
ADD COLUMN IF NOT EXISTS cancellation_reason TEXT;

-- Add comment to the column for documentation
COMMENT ON COLUMN appointments.cancellation_reason IS 'Stores the reason provided when an appointment is cancelled';

-- Verify the column was added
SELECT column_name, data_type, is_nullable 
FROM information_schema.columns 
WHERE table_name = 'appointments' 
AND column_name = 'cancellation_reason';
