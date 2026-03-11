-- Fix medicine_code column migration
-- This script adds the medicine_code column and populates it for existing records

-- Step 1: Add the column as nullable first
ALTER TABLE hms.medicines ADD COLUMN IF NOT EXISTS medicine_code VARCHAR(50);

-- Step 2: Populate medicine_code for existing records
UPDATE hms.medicines 
SET medicine_code = 'MED' || LPAD(id::text, 3, '0')
WHERE medicine_code IS NULL;

-- Step 3: Make the column NOT NULL and UNIQUE
ALTER TABLE hms.medicines ALTER COLUMN medicine_code SET NOT NULL;
ALTER TABLE hms.medicines ADD CONSTRAINT uk_medicine_code UNIQUE (medicine_code);

-- Verify the changes
SELECT id, medicine_name, medicine_code FROM hms.medicines ORDER BY id;
