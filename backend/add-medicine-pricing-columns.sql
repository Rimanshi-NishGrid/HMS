-- Add new pricing and batch columns to medicines table

-- Add batch_number column
ALTER TABLE medicines 
ADD COLUMN IF NOT EXISTS batch_number VARCHAR(100);

-- Add GST percentage column
ALTER TABLE medicines 
ADD COLUMN IF NOT EXISTS gst_percentage DECIMAL(5,2) DEFAULT 0.00;

-- Add purchase_price column
ALTER TABLE medicines 
ADD COLUMN IF NOT EXISTS purchase_price DECIMAL(10,2) DEFAULT 0.00;

-- Add sell_price column (different from MRP)
ALTER TABLE medicines 
ADD COLUMN IF NOT EXISTS sell_price DECIMAL(10,2) DEFAULT 0.00;

-- Add profit column (calculated: sell_price - purchase_price)
ALTER TABLE medicines 
ADD COLUMN IF NOT EXISTS profit DECIMAL(10,2) GENERATED ALWAYS AS (sell_price - purchase_price) STORED;

-- Add comments for clarity
COMMENT ON COLUMN medicines.batch_number IS 'Batch number for medicine tracking';
COMMENT ON COLUMN medicines.gst_percentage IS 'GST percentage (e.g., 5.00, 12.00, 18.00)';
COMMENT ON COLUMN medicines.purchase_price IS 'Price at which medicine was purchased';
COMMENT ON COLUMN medicines.mrp IS 'Maximum Retail Price (already exists)';
COMMENT ON COLUMN medicines.sell_price IS 'Actual selling price to customer';
COMMENT ON COLUMN medicines.profit IS 'Profit per unit (sell_price - purchase_price) - Auto-calculated';

-- Show updated table structure
SELECT 
    column_name,
    data_type,
    character_maximum_length,
    numeric_precision,
    numeric_scale,
    is_nullable,
    column_default
FROM information_schema.columns
WHERE table_schema = 'hms' 
  AND table_name = 'medicines'
ORDER BY ordinal_position;
