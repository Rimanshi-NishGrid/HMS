-- Simple fix for duplicate consultation numbers
-- Delete all appointments with duplicate consultation numbers except the first one

-- Step 1: Identify and delete duplicate appointments (keeping the oldest one)
DELETE a1 FROM appointments a1
INNER JOIN appointments a2 
WHERE a1.consultation_number = a2.consultation_number
AND a1.id > a2.id
AND a1.consultation_number IS NOT NULL;

-- Step 2: Verify no duplicates remain
SELECT consultation_number, COUNT(*) as count
FROM appointments
WHERE consultation_number IS NOT NULL
GROUP BY consultation_number
HAVING COUNT(*) > 1;

-- If you see any results above, run this to see them:
-- SELECT * FROM appointments WHERE consultation_number IN (
--     SELECT consultation_number FROM appointments 
--     WHERE consultation_number IS NOT NULL
--     GROUP BY consultation_number HAVING COUNT(*) > 1
-- ) ORDER BY consultation_number, id;
