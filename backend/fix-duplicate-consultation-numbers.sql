-- Fix duplicate consultation numbers by regenerating them
-- This script will update all appointments with duplicate consultation numbers

-- First, let's see if there are duplicates
SELECT consultation_number, COUNT(*) as count
FROM appointments
WHERE consultation_number IS NOT NULL
GROUP BY consultation_number
HAVING COUNT(*) > 1;

-- Update duplicate consultation numbers
-- We'll add a suffix to make them unique temporarily
UPDATE appointments a1
SET consultation_number = CONCAT(consultation_number, '-DUP-', a1.id)
WHERE consultation_number IN (
    SELECT consultation_number
    FROM (
        SELECT consultation_number
        FROM appointments
        WHERE consultation_number IS NOT NULL
        GROUP BY consultation_number
        HAVING COUNT(*) > 1
    ) AS duplicates
)
AND a1.id NOT IN (
    SELECT MIN(id)
    FROM appointments
    WHERE consultation_number IS NOT NULL
    GROUP BY consultation_number
);

-- Now regenerate proper consultation numbers for the duplicates
SET @counter = (
    SELECT COALESCE(MAX(CAST(SUBSTRING_INDEX(consultation_number, '-', -1) AS UNSIGNED)), 0)
    FROM appointments
    WHERE consultation_number LIKE 'YAS-2026-%'
    AND consultation_number NOT LIKE '%DUP%'
);

UPDATE appointments
SET consultation_number = CONCAT('YAS-2026-', LPAD(@counter := @counter + 1, 5, '0'))
WHERE consultation_number LIKE '%DUP%'
ORDER BY id;

-- Verify no more duplicates
SELECT consultation_number, COUNT(*) as count
FROM appointments
WHERE consultation_number IS NOT NULL
GROUP BY consultation_number
HAVING COUNT(*) > 1;
