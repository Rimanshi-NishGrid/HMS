-- Add discount_amount column to appointments table
ALTER TABLE hms.appointments 
ADD COLUMN IF NOT EXISTS discount_amount NUMERIC(10,2) DEFAULT 0;

-- Add comment to the column
COMMENT ON COLUMN hms.appointments.discount_amount IS 'Discount amount applied to consultation fee';

-- Update existing records to have 0 as default discount
UPDATE hms.appointments 
SET discount_amount = 0 
WHERE discount_amount IS NULL;
