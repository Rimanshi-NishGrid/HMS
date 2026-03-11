-- Add brand and rack_number columns to medicines table

-- Add brand column
ALTER TABLE medicines 
ADD COLUMN IF NOT EXISTS brand VARCHAR(200);

-- Add rack_number column (storage location)
ALTER TABLE medicines 
ADD COLUMN IF NOT EXISTS rack_number VARCHAR(50);

-- Add comments
COMMENT ON COLUMN medicines.brand IS 'Medicine brand/company name';
COMMENT ON COLUMN medicines.rack_number IS 'Storage rack/location number';

-- Show updated columns
SELECT column_name, data_type, character_maximum_length
FROM information_schema.columns
WHERE table_schema = 'hms' 
  AND table_name = 'medicines'
  AND column_name IN ('brand', 'rack_number', 'batch_number', 'gst_percentage', 'purchase_price', 'sell_price', 'profit')
ORDER BY column_name;
