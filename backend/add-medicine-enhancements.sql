-- Add enhancements to medicines table for file upload and patient category
-- This script adds new columns for document storage and patient category
-- PostgreSQL version

-- Add columns for file upload functionality
ALTER TABLE hms.medicines 
ADD COLUMN IF NOT EXISTS invoice_document_path VARCHAR(500),
ADD COLUMN IF NOT EXISTS invoice_document_name VARCHAR(255),
ADD COLUMN IF NOT EXISTS invoice_document_type VARCHAR(50),
ADD COLUMN IF NOT EXISTS invoice_document_size BIGINT,
ADD COLUMN IF NOT EXISTS payment_status VARCHAR(50) DEFAULT 'PENDING',
ADD COLUMN IF NOT EXISTS payment_reference VARCHAR(100);

-- Add column for patient category
ALTER TABLE hms.medicines 
ADD COLUMN IF NOT EXISTS patient_category VARCHAR(50) DEFAULT 'WALKING_CUSTOMER';

-- Add comments to columns for documentation
COMMENT ON COLUMN hms.medicines.invoice_document_path IS 'Path to uploaded invoice/document file';
COMMENT ON COLUMN hms.medicines.invoice_document_name IS 'Original name of uploaded document';
COMMENT ON COLUMN hms.medicines.invoice_document_type IS 'MIME type of uploaded document';
COMMENT ON COLUMN hms.medicines.invoice_document_size IS 'Size of uploaded document in bytes';
COMMENT ON COLUMN hms.medicines.payment_status IS 'Payment status: PENDING, PAID, PARTIAL';
COMMENT ON COLUMN hms.medicines.payment_reference IS 'Payment reference number or notes';
COMMENT ON COLUMN hms.medicines.patient_category IS 'Patient category: OPD, IPD, DAYCARE, EMERGENCY, WALKING_CUSTOMER';

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_medicines_patient_category ON hms.medicines(patient_category);
CREATE INDEX IF NOT EXISTS idx_medicines_payment_status ON hms.medicines(payment_status);

-- Show the updated table structure
SELECT 'New columns added successfully:' as status;

-- Verify the new columns
SELECT 
    column_name, 
    data_type, 
    is_nullable, 
    column_default,
    CASE 
        WHEN column_name IN ('invoice_document_path', 'invoice_document_name', 'invoice_document_type', 'invoice_document_size', 'payment_status', 'payment_reference', 'patient_category') 
        THEN '✅ NEW COLUMN' 
        ELSE '' 
    END as status
FROM information_schema.columns 
WHERE table_schema = 'hms' 
  AND table_name = 'medicines' 
  AND column_name IN ('invoice_document_path', 'invoice_document_name', 'invoice_document_type', 'invoice_document_size', 'payment_status', 'payment_reference', 'patient_category')
ORDER BY ordinal_position;

-- Sample update to set default values for existing records (optional)
-- UPDATE hms.medicines 
-- SET patient_category = 'WALKING_CUSTOMER' 
-- WHERE patient_category IS NULL;

-- UPDATE hms.medicines 
-- SET payment_status = 'PENDING' 
-- WHERE payment_status IS NULL;