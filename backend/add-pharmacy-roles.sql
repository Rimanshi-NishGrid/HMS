-- Add Pharmacy Roles for User Management
-- This script adds pharmacy-specific roles if they don't already exist
-- PostgreSQL version

-- Check current roles
SELECT 'Current roles in system:' as info;
SELECT id, role_name, description FROM hms.roles ORDER BY role_name;

-- Add PHARMACIST role if it doesn't exist
INSERT INTO hms.roles (role_name, description, created_at, updated_at)
SELECT 'PHARMACIST', 'Pharmacy staff with access to billing, inventory, and sales', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM hms.roles WHERE role_name = 'PHARMACIST');

-- Add PHARMACY_STAFF role if it doesn't exist
INSERT INTO hms.roles (role_name, description, created_at, updated_at)
SELECT 'PHARMACY_STAFF', 'Pharmacy staff with limited access to specific functions', NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM hms.roles WHERE role_name = 'PHARMACY_STAFF');

-- Verify roles were added
SELECT 'Roles after insertion:' as info;
SELECT id, role_name, description FROM hms.roles WHERE role_name IN ('PHARMACIST', 'PHARMACY_STAFF', 'ADMIN');

-- Show sample query to assign PHARMACIST role to a user
SELECT 'To assign PHARMACIST role to a user, use:' as info;
SELECT 'INSERT INTO hms.user_roles (user_id, role_id) VALUES ([USER_ID], (SELECT id FROM hms.roles WHERE role_name = ''PHARMACIST''));' as sample_query;