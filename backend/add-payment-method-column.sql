-- Add payment_method column to appointments table
ALTER TABLE hms.appointments 
ADD COLUMN IF NOT EXISTS payment_method VARCHAR(20);

-- Add comment to the column
COMMENT ON COLUMN hms.appointments.payment_method IS 'Payment method used: CASH, CARD, or UPI';

-- Update existing records to have CASH as default payment method
UPDATE hms.appointments 
SET payment_method = 'CASH' 
WHERE payment_method IS NULL;
