-- Add bill_number column to appointments table
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS bill_number VARCHAR(50) UNIQUE;

-- Add index for better performance
CREATE INDEX IF NOT EXISTS idx_appointments_bill_number ON appointments(bill_number);

-- Verify the column was added
SELECT column_name, data_type, character_maximum_length 
FROM information_schema.columns 
WHERE table_name = 'appointments' AND column_name = 'bill_number';
