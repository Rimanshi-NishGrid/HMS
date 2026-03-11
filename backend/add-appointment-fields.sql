-- Add referred_by and patient_category columns to appointments table

-- Add referred_by column
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS referred_by VARCHAR(200);

-- Add patient_category column
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS patient_category VARCHAR(100);

-- Add transaction_id column
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS transaction_id VARCHAR(100);

-- Add bank_name column
ALTER TABLE appointments ADD COLUMN IF NOT EXISTS bank_name VARCHAR(100);

-- Set default value for existing records
UPDATE appointments SET patient_category = 'PAY_PATIENT' WHERE patient_category IS NULL;

-- Verify the changes
SELECT column_name, data_type, character_maximum_length 
FROM information_schema.columns 
WHERE table_name = 'appointments' 
AND column_name IN ('referred_by', 'patient_category', 'transaction_id', 'bank_name');
