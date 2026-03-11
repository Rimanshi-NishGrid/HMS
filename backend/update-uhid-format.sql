-- Update existing patient UHIDs to new 4-digit format
-- This script converts existing UHIDs from "HOSP001-PT0001" format to "0001" format

-- First, let's see current UHIDs
SELECT id, uhid, first_name, last_name FROM hms.patients ORDER BY id;

-- Update UHIDs to 4-digit format based on patient ID order
-- This will assign 0001, 0002, 0003, etc. based on creation order

UPDATE hms.patients
SET uhid = LPAD(ROW_NUMBER() OVER (PARTITION BY hospital_id ORDER BY id)::TEXT, 4, '0');

-- Verify the changes
SELECT id, uhid, first_name, last_name FROM hms.patients ORDER BY id;

-- Note: If you want to reset and start fresh from 0001:
-- UPDATE hms.patients SET uhid = LPAD(ROW_NUMBER() OVER (PARTITION BY hospital_id ORDER BY id)::TEXT, 4, '0');
