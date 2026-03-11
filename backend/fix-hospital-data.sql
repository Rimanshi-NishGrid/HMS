-- Fix Hospital Data Script for PostgreSQL
-- Run this script to fix missing hospital associations

-- ============================================
-- 1. VERIFY HOSPITAL EXISTS
-- ============================================
SELECT 'Checking if hospital exists...' as step;
SELECT * FROM hms.hospitals WHERE id = 1;

-- ============================================
-- 2. CHECK USERS WITHOUT HOSPITAL
-- ============================================
SELECT 'Users without hospital_id:' as step;
SELECT id, username, first_name, last_name, email, hospital_id
FROM hms.users
WHERE hospital_id IS NULL;

-- ============================================
-- 3. FIX USERS WITHOUT HOSPITAL
-- ============================================
SELECT 'Fixing users without hospital_id...' as step;
UPDATE hms.users
SET hospital_id = 1
WHERE hospital_id IS NULL;

-- ============================================
-- 4. VERIFY DOCTOR WITH REGISTRATION NUMBER
-- ============================================
SELECT 'Checking doctor HOSP001-103...' as step;
SELECT u.id, u.username, u.first_name, u.last_name, u.hospital_id, 
       d.id as doctor_id, d.registration_number, d.specialization
FROM hms.users u
LEFT JOIN hms.doctors d ON d.user_id = u.id
WHERE d.registration_number = 'HOSP001-103';

-- ============================================
-- 5. LIST ALL DOCTORS WITH HOSPITAL
-- ============================================
SELECT 'All doctors:' as step;
SELECT d.id, d.registration_number, d.specialization,
       u.id as user_id, u.username, u.first_name, u.last_name, u.hospital_id
FROM hms.doctors d
JOIN hms.users u ON d.user_id = u.id
ORDER BY d.id;

-- ============================================
-- 6. LIST ALL PATIENTS WITH HOSPITAL
-- ============================================
SELECT 'All patients:' as step;
SELECT p.id, p.uhid, p.first_name, p.last_name,
       u.hospital_id
FROM hms.patients p
LEFT JOIN hms.users u ON p.user_id = u.id
ORDER BY p.id;

-- ============================================
-- 7. VERIFY SUPERADMINS
-- ============================================
SELECT 'SuperAdmins:' as step;
SELECT u.id, u.username, u.first_name, u.last_name, u.hospital_id, u.status,
       string_agg(r.role_name, ',') as roles
FROM hms.users u
JOIN hms.user_roles ur ON u.id = ur.user_id
JOIN hms.roles r ON ur.role_id = r.id
WHERE r.role_name = 'SUPER_ADMIN'
GROUP BY u.id, u.username, u.first_name, u.last_name, u.hospital_id, u.status;

-- ============================================
-- 8. SUMMARY COUNTS
-- ============================================
SELECT 'Summary:' as step;
SELECT 
    (SELECT COUNT(*) FROM hms.hospitals) as total_hospitals,
    (SELECT COUNT(*) FROM hms.users WHERE hospital_id = 1) as users_hospital_1,
    (SELECT COUNT(*) FROM hms.users WHERE hospital_id IS NULL) as users_no_hospital,
    (SELECT COUNT(*) FROM hms.doctors d JOIN hms.users u ON d.user_id = u.id WHERE u.hospital_id = 1) as doctors_hospital_1,
    (SELECT COUNT(*) FROM hms.patients p LEFT JOIN hms.users u ON p.user_id = u.id WHERE u.hospital_id = 1 OR p.user_id IS NULL) as patients_hospital_1;

SELECT 'Script completed!' as status;
