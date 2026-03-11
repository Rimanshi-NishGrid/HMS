-- Add manufacturing_date, expiry_date, and available_quantity columns to medicines table
SET search_path TO hms;

-- Add columns if they don't exist
ALTER TABLE medicines 
ADD COLUMN IF NOT EXISTS manufacturing_date DATE,
ADD COLUMN IF NOT EXISTS expiry_date DATE;

-- Update available_quantity to be NOT NULL with default 0 if it's currently nullable
ALTER TABLE medicines 
ALTER COLUMN available_quantity SET DEFAULT 0;

-- Update existing NULL values to 0
UPDATE medicines 
SET available_quantity = 0 
WHERE available_quantity IS NULL;

COMMENT ON COLUMN medicines.manufacturing_date IS 'Manufacturing date of the medicine';
COMMENT ON COLUMN medicines.expiry_date IS 'Expiry date of the medicine';
COMMENT ON COLUMN medicines.available_quantity IS 'Number of units available in stock';
